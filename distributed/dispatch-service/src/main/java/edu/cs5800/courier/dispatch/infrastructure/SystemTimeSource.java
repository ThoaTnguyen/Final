package edu.cs5800.courier.dispatch.infrastructure;

import edu.cs5800.courier.dispatch.domain.weather.TimeSource;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SystemTimeSource implements TimeSource {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
