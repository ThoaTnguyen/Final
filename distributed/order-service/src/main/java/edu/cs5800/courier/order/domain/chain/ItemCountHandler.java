package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;

public final class ItemCountHandler extends OrderHandler {

    public static final int MAX_ITEMS = 6;

    @Override
    protected void check(DeliveryOrder order) {
        if (order.itemCount() > MAX_ITEMS) {
            throw new OrderException(422, "Orders are limited to " + MAX_ITEMS + " items");
        }
    }
}
