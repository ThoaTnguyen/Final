package edu.cs5800.courier.dispatch.domain.weather;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;

/** Decorator: adds a call count and a log line around another {@link WeatherPort}. */
public final class LoggingWeatherDecorator implements WeatherPort, WeatherDiagnostics {

    private static final Logger log = LoggerFactory.getLogger(LoggingWeatherDecorator.class);

    private final WeatherPort delegate;
    private final LongAdder calls = new LongAdder();

    public LoggingWeatherDecorator(WeatherPort delegate) {
        this.delegate = delegate;
    }

    @Override
    public WeatherSnapshot current(double latitude, double longitude) {
        calls.increment();
        log.info("Weather lookup lat={} lon={}", latitude, longitude);
        return delegate.current(latitude, longitude);
    }

    @Override
    public Map<String, Long> stats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("logCalls", calls.sum());
        if (delegate instanceof WeatherDiagnostics diagnostics) {
            stats.putAll(diagnostics.stats());
        }
        return stats;
    }
}
