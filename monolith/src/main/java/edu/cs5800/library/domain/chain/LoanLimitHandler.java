package edu.cs5800.library.domain.chain;

public final class LoanLimitHandler extends CheckoutHandler {

    @Override
    protected void check(CheckoutContext context) {
        if (context.openLoanCount() >= context.policy().maxOpenLoans()) {
            throw reject(409, context.patron().membership() + " patrons may borrow at most "
                    + context.policy().maxOpenLoans() + " item(s)");
        }
    }
}
