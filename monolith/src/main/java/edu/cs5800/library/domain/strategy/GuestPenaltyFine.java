package edu.cs5800.library.domain.strategy;

/**
 * Guests pay a flat first-day penalty, then a daily rate. Distinct algorithm from {@link StandardDailyFine}.
 */
public final class GuestPenaltyFine implements FineStrategy {

    private final int firstDayCents;
    private final int extraDayCents;

    public GuestPenaltyFine(int firstDayCents, int extraDayCents) {
        this.firstDayCents = firstDayCents;
        this.extraDayCents = extraDayCents;
    }

    @Override
    public String name() {
        return "guest-penalty-" + firstDayCents + "-plus-" + extraDayCents;
    }

    @Override
    public int assessCents(int daysLate) {
        if (daysLate <= 0) {
            return 0;
        }
        return firstDayCents + (daysLate - 1) * extraDayCents;
    }
}
