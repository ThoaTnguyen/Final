package edu.cs5800.library.domain.chain;

import edu.cs5800.library.domain.CirculationException;

/**
 * Chain of Responsibility: each link either rejects the checkout or forwards to the next link.
 * A rejection throws, which stops the chain. Adding a rule means adding a link, not editing checkout.
 */
public abstract class CheckoutHandler {

    private CheckoutHandler next;

    public final CheckoutHandler link(CheckoutHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(CheckoutContext context) {
        check(context);
        if (next != null) {
            next.handle(context);
        }
    }

    protected abstract void check(CheckoutContext context);

    protected CirculationException reject(int status, String message) {
        return new CirculationException(status, message);
    }
}
