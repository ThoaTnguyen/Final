package edu.cs5800.library.domain.decorator;

import edu.cs5800.library.domain.Loan;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ReceiptDecoratorTest {

    @Test
    void decoratorsAppendFineAndHoldLinesWithoutChangingTheBaseReceipt() {
        Loan loan = new Loan("loan-1", "copy-1", "book-1", "patron-1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15));
        Receipt receipt = new PlainLoanReceipt("Returned", loan, "Dune");
        receipt = new FineNoticeDecorator(receipt, 400);
        receipt = new HoldNoticeDecorator(receipt, 2);

        assertThat(receipt.text())
                .startsWith("Returned | loan loan-1 | Dune | due 2026-01-15")
                .contains("fine $4.00")
                .contains("waiting holds: 2");
    }
}
