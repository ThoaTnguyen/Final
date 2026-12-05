package edu.cs5800.library.domain.strategy;

/**
 * Guests pay a flat first-day penalty, then a daily rate. Distinct algorithm from {@link StandardDailyFine}.
 */
public final class GuestPenaltyFine implements FineStrategy {

    @Override
    public String name() {
        return "guest-penalty-200-plus-100";
    }

    @Override
    public int assessCents(int daysLate) {
        if (daysLate <= 0) {
            return 0;
        }
        return 200 + (daysLate - 1) * 100;
    }
}
