package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;

/**
 * Chain of Responsibility for order policy. Each link rejects or forwards.
 * Structural checks live in the builder; these links are business rules.
 */
public abstract class OrderHandler {

    private OrderHandler next;

    public final OrderHandler link(OrderHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(DeliveryOrder order) {
        check(order);
        if (next != null) {
            next.handle(order);
        }
    }

    protected abstract void check(DeliveryOrder order);
}
