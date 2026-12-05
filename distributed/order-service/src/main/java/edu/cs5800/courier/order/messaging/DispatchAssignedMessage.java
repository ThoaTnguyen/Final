package edu.cs5800.courier.order.messaging;

import java.time.Instant;

/** Wire contract consumed from routing key {@code dispatch.assigned}. */
public record DispatchAssignedMessage(
        String orderId,
        String courierId,
        String courierName,
        String vehicle,
        String strategy,
        String weatherSummary,
        Instant assignedAt
) {
}
