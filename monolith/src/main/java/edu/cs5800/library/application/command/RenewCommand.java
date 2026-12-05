package edu.cs5800.library.application.command;

import edu.cs5800.library.application.CirculationDeps;
import edu.cs5800.library.application.view.RenewView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Loan;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.decorator.PlainLoanReceipt;
import edu.cs5800.library.domain.factory.MembershipPolicy;
import edu.cs5800.library.domain.factory.MembershipPolicyFactory;

public final class RenewCommand implements CirculationCommand<RenewView> {

    private final CirculationDeps deps;
    private final String loanId;

    public RenewCommand(CirculationDeps deps, String loanId) {
        this.deps = deps;
        this.loanId = loanId;
    }

    @Override
    public String name() {
        return "renew " + loanId;
    }

    @Override
    public RenewView execute() {
        Loan loan = deps.loans().findById(loanId)
                .orElseThrow(() -> new CirculationException(404, "Loan not found"));
        if (!loan.isOpen()) {
            throw new CirculationException(409, "Closed loans cannot be renewed");
        }
        Patron patron = deps.patrons().findById(loan.patronId())
                .orElseThrow(() -> new CirculationException(404, "Patron not found"));
        Book book = deps.books().findById(loan.bookId())
                .orElseThrow(() -> new CirculationException(404, "Book not found"));
        MembershipPolicy policy = MembershipPolicyFactory.forType(patron.membership()).create();
        if (loan.renewalCount() >= policy.maxRenewals()) {
            throw new CirculationException(409, "Renewal limit reached");
        }
        if (loan.dueOn().isBefore(deps.clock().today())) {
            throw new CirculationException(409, "Overdue loans cannot be renewed");
        }
        if (deps.holds().countWaiting(book.id()) > 0) {
            throw new CirculationException(409, "Title has patrons waiting");
        }
        loan.extend(policy.loanDays());
        String receipt = new PlainLoanReceipt("Renewed", loan, book.title()).text();
        deps.events().publish(new CirculationEvent(
                CirculationEventType.RENEWED,
                patron.name() + " renewed \"" + book.title() + "\" until " + loan.dueOn(),
                deps.clock().instant()));
        return new RenewView(loan.id(), loan.dueOn(), loan.renewalCount(), receipt);
    }
}
