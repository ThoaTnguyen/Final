package edu.cs5800.library.domain.chain;

public final class PatronActiveHandler extends CheckoutHandler {

    @Override
    protected void check(CheckoutContext context) {
        if (!context.patron().active()) {
            throw reject(409, "Patron account is inactive");
        }
    }
}
