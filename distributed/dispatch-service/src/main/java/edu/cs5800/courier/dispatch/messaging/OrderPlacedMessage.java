package edu.cs5800.courier.dispatch.messaging;

import java.time.Instant;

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
