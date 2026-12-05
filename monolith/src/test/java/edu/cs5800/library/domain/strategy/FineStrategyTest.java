package edu.cs5800.library.domain.strategy;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FineStrategyTest {

    @Test
    void standardDailyFineIsZeroWhenOnTimeAndLinearWhenLate() {
        FineStrategy fine = new StandardDailyFine(25);
        assertThat(fine.assessCents(0)).isZero();
        assertThat(fine.assessCents(2)).isEqualTo(50);
    }

    @Test
    void facultyGraceSkipsTheFirstThreeDays() {
        FineStrategy fine = new GracePeriodFine(3, 10);
        assertThat(fine.assessCents(3)).isZero();
        assertThat(fine.assessCents(4)).isEqualTo(10);
    }

    @Test
    void guestPenaltyChargesAFlatFirstDayThenADailyRate() {
        FineStrategy fine = new GuestPenaltyFine(200, 100);
        assertThat(fine.assessCents(1)).isEqualTo(200);
        assertThat(fine.assessCents(3)).isEqualTo(400);
    }
}
