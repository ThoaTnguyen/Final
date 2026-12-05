package edu.cs5800.library.domain.report;

import java.util.List;

public final class ActivityReport extends TextReport {

    private final List<String> lines;

    public ActivityReport(List<String> lines) {
        this.lines = List.copyOf(lines);
    }

    @Override
    protected String header() {
        return "CIRCULATION ACTIVITY";
    }

    @Override
    protected List<String> rows() {
        return lines;
    }
}
