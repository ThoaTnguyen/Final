package edu.cs5800.library.application;

import edu.cs5800.library.domain.chain.CheckoutHandler;
import edu.cs5800.library.domain.observer.CirculationEventBus;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.HoldRepository;
import edu.cs5800.library.infrastructure.LoanRepository;
import edu.cs5800.library.infrastructure.PatronRepository;

/**
 * Shared receivers used by every circulation command.
 */
public record CirculationDeps(
        PatronRepository patrons,
        BookRepository books,
        CopyRepository copies,
        LoanRepository loans,
        HoldRepository holds,
        AdjustableClock clock,
        CirculationEventBus events,
        CheckoutHandler checkoutChain
) {
}
