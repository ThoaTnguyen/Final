package edu.cs5800.library.domain;

import java.time.Instant;

public record CirculationEvent(CirculationEventType type, String message, Instant at) {
}
