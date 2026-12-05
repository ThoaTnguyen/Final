package edu.cs5800.courier.order.messaging;

import edu.cs5800.courier.order.domain.DeliveryOrder;

import java.time.Instant;

/** Wire contract published on routing key {@code order.placed}. Dispatch and notification both consume it. */
public record OrderPlacedMessage(
        String orderId,
        String customerName,
        String restaurant,
        double dropoffLatitude,
        double dropoffLongitude,
        int itemCount,
        String priority,
        Instant placedAt
) {
    public static OrderPlacedMessage from(DeliveryOrder order) {
        return new OrderPlacedMessage(
                order.id(),
                order.customerName(),
                order.restaurant(),
                order.dropoffLatitude(),
                order.dropoffLongitude(),
                order.itemCount(),
                order.priority().name(),
                order.placedAt());
    }
}
