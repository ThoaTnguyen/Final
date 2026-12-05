package edu.cs5800.library.application.view;

import java.time.LocalDate;

public record ReturnView(
        String loanId,
        String copyId,
        String bookTitle,
        int fineCents,
        int balanceCents,
        String copyStatus,
        String receipt
) {
}
