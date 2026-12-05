package edu.cs5800.library.domain.report;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TextReportTest {

    @Test
    void templateRendersHeaderRowsAndFooterInThatOrder() {
        String text = new OverdueReport(LocalDate.of(2026, 12, 4), List.of("loan-1 due yesterday")).render();
        assertThat(text).isEqualTo("""
                OVERDUE LOANS as of 2026-12-04
                loan-1 due yesterday
                Total: 1""");
    }

    @Test
    void emptyActivityReportStillPrintsTheSkeleton() {
        String text = new ActivityReport(List.of()).render();
        assertThat(text).startsWith("CIRCULATION ACTIVITY\n").endsWith("Total: 0");
    }
}
