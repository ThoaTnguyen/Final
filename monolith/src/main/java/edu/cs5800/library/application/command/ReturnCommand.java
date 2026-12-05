package edu.cs5800.library.application.command;

import edu.cs5800.library.application.CirculationDeps;
import edu.cs5800.library.application.view.ReturnView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.Hold;
import edu.cs5800.library.domain.Loan;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.decorator.FineNoticeDecorator;
import edu.cs5800.library.domain.decorator.HoldNoticeDecorator;
import edu.cs5800.library.domain.decorator.PlainLoanReceipt;
import edu.cs5800.library.domain.decorator.Receipt;
import edu.cs5800.library.domain.factory.MembershipPolicy;
import edu.cs5800.library.domain.factory.MembershipPolicyFactory;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

public final class ReturnCommand implements CirculationCommand<ReturnView> {

    private final CirculationDeps deps;
    private final String copyId;

    public ReturnCommand(CirculationDeps deps, String copyId) {
        this.deps = deps;
        this.copyId = copyId;
    }

    @Override
    public String name() {
        return "return " + copyId;
    }

    @Override
    public ReturnView execute() {
        Loan loan = deps.loans().findOpenByCopy(copyId)
                .orElseThrow(() -> new CirculationException(404, "No open loan for copy " + copyId));
        Patron patron = deps.patrons().findById(loan.patronId())
                .orElseThrow(() -> new CirculationException(404, "Patron not found"));
        Copy copy = deps.copies().findById(copyId)
                .orElseThrow(() -> new CirculationException(404, "Copy not found"));
        Book book = deps.books().findById(loan.bookId())
                .orElseThrow(() -> new CirculationException(404, "Book not found"));
        MembershipPolicy policy = MembershipPolicyFactory.forType(patron.membership()).create();

        FineAssessment fine = assessFine(patron, loan, policy);
        closeLoan(loan, copy, fine.cents());
        Optional<Hold> next = handOffToNextHold(copy, book);
        Receipt receipt = buildReceipt(loan, book, fine.cents(), next);
        publishReturn(patron, book, policy, fine);

        return new ReturnView(loan.id(), copy.id(), book.title(), fine.cents(), patron.balanceCents(), copy.status().name(), receipt.text());
    }

    private FineAssessment assessFine(Patron patron, Loan loan, MembershipPolicy policy) {
        long late = ChronoUnit.DAYS.between(loan.dueOn(), deps.clock().today());
        int daysLate = late < 0 ? 0 : (int) late;
        int fine = policy.fineStrategy().assessCents(daysLate);
        if (fine > 0) {
            patron.charge(fine);
        }
        return new FineAssessment(fine, daysLate);
    }

    private void closeLoan(Loan loan, Copy copy, int fineCents) {
        loan.close(deps.clock().today(), fineCents);
        copy.returnCopy();
    }

    private Optional<Hold> handOffToNextHold(Copy copy, Book book) {
        Optional<Hold> next = deps.holds().nextWaiting(book.id());
        if (next.isPresent()) {
            Hold hold = next.get();
            copy.reserveFor(hold.patronId());
            hold.markReady();
            deps.events().publish(new CirculationEvent(
                    CirculationEventType.HOLD_READY,
                    "\"" + book.title() + "\" is ready for patron " + hold.patronId(),
                    deps.clock().instant()));
        }
        return next;
    }

    private Receipt buildReceipt(Loan loan, Book book, int fineCents, Optional<Hold> next) {
        Receipt receipt = new PlainLoanReceipt("Returned", loan, book.title());
        if (fineCents > 0) {
            receipt = new FineNoticeDecorator(receipt, fineCents);
        }
        if (next.isPresent()) {
            receipt = new HoldNoticeDecorator(receipt, deps.holds().countWaiting(book.id()) + 1);
        }
        return receipt;
    }

    private void publishReturn(Patron patron, Book book, MembershipPolicy policy, FineAssessment fine) {
        deps.events().publish(new CirculationEvent(
                CirculationEventType.RETURNED,
                patron.name() + " returned \"" + book.title() + "\"",
                deps.clock().instant()));
        if (fine.cents() > 0) {
            deps.events().publish(new CirculationEvent(
                    CirculationEventType.FINE_ASSESSED,
                    patron.name() + " owes " + fine.cents() + " cents (" + policy.fineStrategy().name() + ", " + fine.daysLate() + " days late)",
                    deps.clock().instant()));
        }
    }

    private record FineAssessment(int cents, int daysLate) {
    }
}
