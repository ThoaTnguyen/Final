package edu.cs5800.library.application;

import edu.cs5800.library.application.command.CheckoutCommand;
import edu.cs5800.library.application.command.CommandProcessor;
import edu.cs5800.library.application.command.PlaceHoldCommand;
import edu.cs5800.library.application.command.RenewCommand;
import edu.cs5800.library.application.command.ReturnCommand;
import edu.cs5800.library.application.view.CheckoutView;
import edu.cs5800.library.application.view.HoldView;
import edu.cs5800.library.application.view.LoanView;
import edu.cs5800.library.application.view.RenewView;
import edu.cs5800.library.application.view.ReturnView;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Facade: the web layer calls one method. Validation, state, fines, receipts, and notifications stay behind it.
 */
@Service
public class CirculationFacade {

    private final CirculationDeps deps;
    private final CommandProcessor processor;

    public CirculationFacade(CirculationDeps deps, CommandProcessor processor) {
        this.deps = deps;
        this.processor = processor;
    }

    public CheckoutView checkout(String patronId, String copyId) {
        return processor.execute(new CheckoutCommand(deps, patronId, copyId));
    }

    public ReturnView returnCopy(String copyId) {
        return processor.execute(new ReturnCommand(deps, copyId));
    }

    public RenewView renew(String loanId) {
        return processor.execute(new RenewCommand(deps, loanId));
    }

    public HoldView placeHold(String patronId, String bookId) {
        return processor.execute(new PlaceHoldCommand(deps, patronId, bookId));
    }

    public List<LoanView> loans() {
        return deps.loans().findAll().stream().map(LoanView::of).toList();
    }

    public List<HoldView> holds() {
        return deps.holds().findAll().stream().map(HoldView::of).toList();
    }
}
