package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;

import java.util.Collection;
import java.util.Set;

public final class RestaurantHandler extends OrderHandler {

    private final Set<String> partners;

    public RestaurantHandler(Collection<String> partners) {
        this.partners = Set.copyOf(partners);
    }

    @Override
    protected void check(DeliveryOrder order) {
        if (!partners.contains(order.restaurant())) {
            throw new OrderException(422, "Restaurant is outside the Nimbus partner list");
        }
    }
}
