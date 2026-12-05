package edu.cs5800.library.domain.report;

import java.time.LocalDate;
import java.util.List;

public final class OverdueReport extends TextReport {

    private final LocalDate today;
    private final List<String> lines;

    public OverdueReport(LocalDate today, List<String> lines) {
        this.today = today;
        this.lines = List.copyOf(lines);
    }

    @Override
    protected String header() {
        return "OVERDUE LOANS as of " + today;
    }

    @Override
    protected List<String> rows() {
        return lines;
    }
}
