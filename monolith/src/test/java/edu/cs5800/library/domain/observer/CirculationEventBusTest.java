package edu.cs5800.library.domain.observer;

import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CirculationEventBusTest {

    @Test
    void oneEventReachesEveryObserver() {
        AuditLogObserver audit = new AuditLogObserver();
        PatronNoticeObserver notices = new PatronNoticeObserver();
        CirculationEventBus bus = new CirculationEventBus(List.of(audit, notices));

        bus.publish(new CirculationEvent(CirculationEventType.CHECKED_OUT, "Ada checked out Dune", Instant.parse("2026-12-01T00:00:00Z")));

        assertThat(audit.all()).hasSize(1);
        assertThat(notices.all()).hasSize(1);
        assertThat(notices.all().getFirst().channel()).isEqualTo("email");
        assertThat(notices.all().getFirst().message()).contains("CHECKED_OUT");
    }
}
