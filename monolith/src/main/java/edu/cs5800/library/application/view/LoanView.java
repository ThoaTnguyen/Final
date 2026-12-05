package edu.cs5800.library.application.view;

import edu.cs5800.library.domain.Loan;

import java.time.LocalDate;

public record LoanView(
        String id,
        String copyId,
        String bookId,
        String patronId,
        LocalDate checkedOutOn,
        LocalDate dueOn,
        LocalDate returnedOn,
        int fineCents,
        int renewalCount,
        boolean open
) {
    public static LoanView of(Loan loan) {
        return new LoanView(
                loan.id(),
                loan.copyId(),
                loan.bookId(),
                loan.patronId(),
                loan.checkedOutOn(),
                loan.dueOn(),
                loan.returnedOn(),
                loan.fineCents(),
                loan.renewalCount(),
                loan.isOpen());
    }
}
