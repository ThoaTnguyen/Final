package edu.cs5800.library.application;

import edu.cs5800.library.application.view.PatronView;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.observer.CirculationEventBus;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.LoanRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.springframework.stereotype.Service;

@Service
public class PatronAccountService {

    private final PatronRepository patrons;
    private final LoanRepository loans;
    private final AdjustableClock clock;
    private final CirculationEventBus events;

    public PatronAccountService(
            PatronRepository patrons,
            LoanRepository loans,
            AdjustableClock clock,
            CirculationEventBus events
    ) {
        this.patrons = patrons;
        this.loans = loans;
        this.clock = clock;
        this.events = events;
    }

    public PatronView pay(String patronId, int amountCents) {
        Patron patron = requirePatron(patronId);
        patron.pay(amountCents);
        events.publish(new CirculationEvent(
                CirculationEventType.PAYMENT,
                patron.name() + " paid " + amountCents + " cents",
                clock.instant()));
        return PatronView.of(patron);
    }

    public PatronView deactivate(String patronId) {
        Patron patron = requirePatron(patronId);
        if (!loans.findOpenByPatron(patronId).isEmpty()) {
            throw new CirculationException(409, "Return open loans before deactivating the account");
        }
        patron.deactivate();
        events.publish(new CirculationEvent(
                CirculationEventType.PATRON_DEACTIVATED,
                patron.name() + " was deactivated",
                clock.instant()));
        return PatronView.of(patron);
    }

    private Patron requirePatron(String id) {
        return patrons.findById(id).orElseThrow(() -> new CirculationException(404, "Patron not found"));
    }
}
