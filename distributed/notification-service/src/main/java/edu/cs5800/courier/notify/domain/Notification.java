package edu.cs5800.courier.notify.domain;

import java.time.Instant;

public record Notification(String type, String orderId, String message, Instant at) {
}
