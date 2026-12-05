package edu.cs5800.library.application.view;

import java.time.LocalDate;

public record RenewView(String loanId, LocalDate dueOn, int renewalCount, String receipt) {
}
