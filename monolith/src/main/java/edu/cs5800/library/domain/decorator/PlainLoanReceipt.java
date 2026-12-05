package edu.cs5800.library.domain.decorator;

import edu.cs5800.library.domain.Loan;

import java.time.LocalDate;

public final class PlainLoanReceipt implements Receipt {

    private final String action;
    private final String loanId;
    private final String title;
    private final LocalDate dueOn;

    public PlainLoanReceipt(String action, Loan loan, String title) {
        this.action = action;
        this.loanId = loan.id();
        this.title = title;
        this.dueOn = loan.dueOn();
    }

    @Override
    public String text() {
        return action + " | loan " + loanId + " | " + title + " | due " + dueOn;
    }
}
