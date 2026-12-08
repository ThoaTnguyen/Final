package edu.cs5800.courier.messaging;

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
}
