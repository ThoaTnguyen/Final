package edu.cs5800.library.domain.strategy;

public final class GracePeriodFine implements FineStrategy {

    private final int graceDays;
    private final int centsPerDay;

    public GracePeriodFine(int graceDays, int centsPerDay) {
        this.graceDays = graceDays;
        this.centsPerDay = centsPerDay;
    }

    @Override
    public String name() {
        return "grace-" + graceDays + "-then-" + centsPerDay;
    }

    @Override
    public int assessCents(int daysLate) {
        int billable = daysLate - graceDays;
        if (billable <= 0) {
            return 0;
        }
        return billable * centsPerDay;
    }
}
