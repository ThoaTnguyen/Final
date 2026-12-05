package edu.cs5800.library.application.view;

import java.time.LocalDate;

public record CheckoutView(
        String loanId,
        String copyId,
        String bookTitle,
        String patronId,
        LocalDate dueOn,
        int balanceCents,
        String receipt
) {
}
