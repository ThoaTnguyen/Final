package edu.cs5800.courier.messaging;

import java.time.Instant;

/** Wire contract published on routing key {@code dispatch.assigned}. */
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
