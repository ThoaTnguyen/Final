package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;

import java.util.Set;

public final class RestaurantHandler extends OrderHandler {

    public static final Set<String> PARTNERS = Set.of("Pho Bac", "Pike Place Chowder", "Tamarind Tree");

    @Override
    protected void check(DeliveryOrder order) {
        if (!PARTNERS.contains(order.restaurant())) {
            throw new OrderException(422, "Restaurant is outside the Nimbus partner list");
        }
    }
}
