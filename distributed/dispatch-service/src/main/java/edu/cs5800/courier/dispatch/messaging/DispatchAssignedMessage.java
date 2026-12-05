package edu.cs5800.courier.dispatch.messaging;

import java.time.Instant;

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
