package edu.cs5800.courier.dispatch.domain.weather;

import java.time.Instant;

public interface TimeSource {
    Instant now();
}
