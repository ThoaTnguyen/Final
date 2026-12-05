package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.CirculationException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * Desk clock. Tests and the demo can move it forward so fines do not depend on waiting overnight.
 * One Spring bean per application context (container-managed singleton).
 */
@Component
public class AdjustableClock {

    private final ZoneId zone = ZoneId.of("America/Los_Angeles");
    private Instant current = Instant.now();

    public synchronized LocalDate today() {
        return LocalDate.ofInstant(current, zone);
    }

    public synchronized Instant instant() {
        return current;
    }

    public synchronized void advanceDays(long days) {
        if (days < 0) {
            throw new CirculationException(400, "Cannot move the clock backward");
        }
        current = current.plus(days, ChronoUnit.DAYS);
    }

    public synchronized void reset() {
        current = Instant.now();
    }
}
