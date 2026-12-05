package edu.cs5800.courier.dispatch.domain;

import java.time.Instant;

public record Assignment(
        String orderId,
        String courierId,
        String courierName,
        String vehicle,
        String strategy,
        String weatherSummary,
        Instant assignedAt
) {
}
