package edu.cs5800.courier.order.domain.chain;

import java.util.Collection;
import java.util.List;

public final class OrderValidation {

    private OrderValidation() {
    }

    public static OrderHandler chain() {
        return chain(47.4, 47.8, -122.5, -122.2, List.of("Pho Bac", "Pike Place Chowder", "Tamarind Tree"));
    }

    public static OrderHandler chain(
            double minLatitude,
            double maxLatitude,
            double minLongitude,
            double maxLongitude,
            Collection<String> partners
    ) {
        OrderHandler head = new ItemCountHandler();
        head.link(new RestaurantHandler(partners))
                .link(new ServiceAreaHandler(minLatitude, maxLatitude, minLongitude, maxLongitude));
        return head;
    }
}
