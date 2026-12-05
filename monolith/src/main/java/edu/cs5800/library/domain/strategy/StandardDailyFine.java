package edu.cs5800.library.domain.strategy;

public final class StandardDailyFine implements FineStrategy {

    private final int centsPerDay;

    public StandardDailyFine(int centsPerDay) {
        this.centsPerDay = centsPerDay;
    }

    @Override
    public String name() {
        return "standard-daily-" + centsPerDay;
    }

    @Override
    public int assessCents(int daysLate) {
        if (daysLate <= 0) {
            return 0;
        }
        return daysLate * centsPerDay;
    }
}
