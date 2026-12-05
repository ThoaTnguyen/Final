package edu.cs5800.library.application.command;

import edu.cs5800.library.application.CirculationDeps;
import edu.cs5800.library.application.view.CheckoutView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.CopyStatus;
import edu.cs5800.library.domain.IdGenerator;
import edu.cs5800.library.domain.Loan;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.chain.CheckoutContext;
import edu.cs5800.library.domain.decorator.HoldNoticeDecorator;
import edu.cs5800.library.domain.decorator.PlainLoanReceipt;
import edu.cs5800.library.domain.decorator.Receipt;
import edu.cs5800.library.domain.factory.MembershipPolicy;
import edu.cs5800.library.domain.factory.MembershipPolicyFactory;

import java.time.LocalDate;
import java.util.List;

public final class CheckoutCommand implements CirculationCommand<CheckoutView> {

    private final CirculationDeps deps;
    private final String patronId;
    private final String copyId;

    public CheckoutCommand(CirculationDeps deps, String patronId, String copyId) {
        this.deps = deps;
        this.patronId = patronId;
        this.copyId = copyId;
    }

    @Override
    public String name() {
        return "checkout " + copyId + " -> " + patronId;
    }

    @Override
    public CheckoutView execute() {
        Patron patron = deps.patrons().findById(patronId)
                .orElseThrow(() -> new CirculationException(404, "Patron not found"));
        Copy copy = deps.copies().findById(copyId)
                .orElseThrow(() -> new CirculationException(404, "Copy not found"));
        Book book = deps.books().findById(copy.bookId())
                .orElseThrow(() -> new CirculationException(404, "Book not found"));
        MembershipPolicy policy = MembershipPolicyFactory.forType(patron.membership()).create();
        List<Loan> open = deps.loans().findOpenByPatron(patron.id());
        deps.checkoutChain().handle(new CheckoutContext(patron, copy, book, open.size(), policy));

        boolean claimingReservedCopy = copy.status() == CopyStatus.ON_HOLD
                && patron.id().equals(copy.holdPatronId());
        copy.checkout(patron.id());
        if (claimingReservedCopy) {
            deps.holds().findReady(book.id(), patron.id()).ifPresent(hold -> hold.fulfill());
        }

        LocalDate today = deps.clock().today();
        Loan loan = new Loan(
                IdGenerator.INSTANCE.next("loan"),
                copy.id(),
                book.id(),
                patron.id(),
                today,
                today.plusDays(policy.loanDays()));
        deps.loans().save(loan);

        int waiting = deps.holds().countWaiting(book.id());
        Receipt receipt = new PlainLoanReceipt("Checked out", loan, book.title());
        if (waiting > 0) {
            receipt = new HoldNoticeDecorator(receipt, waiting);
        }

        deps.events().publish(new CirculationEvent(
                CirculationEventType.CHECKED_OUT,
                patron.name() + " checked out \"" + book.title() + "\" due " + loan.dueOn(),
                deps.clock().instant()));

        return new CheckoutView(
                loan.id(), copy.id(), book.title(), patron.id(), loan.dueOn(), patron.balanceCents(), receipt.text());
    }
}
