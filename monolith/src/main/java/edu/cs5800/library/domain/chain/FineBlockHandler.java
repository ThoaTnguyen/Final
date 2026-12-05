package edu.cs5800.library.domain.chain;

public final class FineBlockHandler extends CheckoutHandler {

    @Override
    protected void check(CheckoutContext context) {
        int balance = context.patron().balanceCents();
        int threshold = context.policy().fineBlockThresholdCents();
        if (balance >= threshold) {
            throw reject(409, "Outstanding balance of " + balance
                    + " cents blocks checkout (limit " + threshold + " cents)");
        }
    }
}
