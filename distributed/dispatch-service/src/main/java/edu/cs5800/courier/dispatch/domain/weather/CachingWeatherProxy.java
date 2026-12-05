package edu.cs5800.courier.dispatch.domain.weather;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Proxy: repeats of the same rounded coordinate skip the public API until the TTL expires.
 */
public final class CachingWeatherProxy implements WeatherPort, WeatherDiagnostics {

    private final WeatherPort delegate;
    private final TimeSource clock;
    private final long ttlSeconds;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();
    private final LongAdder hits = new LongAdder();
    private final LongAdder misses = new LongAdder();

    public CachingWeatherProxy(WeatherPort delegate, TimeSource clock, long ttlSeconds) {
        this.delegate = delegate;
        this.clock = clock;
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public WeatherSnapshot current(double latitude, double longitude) {
        String key = String.format(Locale.US, "%.2f,%.2f", latitude, longitude);
        Instant now = clock.now();
        Cached cached = cache.get(key);
        if (cached != null && now.isBefore(cached.expiresAt())) {
            hits.increment();
            return cached.snapshot();
        }
        misses.increment();
        WeatherSnapshot fresh = delegate.current(latitude, longitude);
        cache.put(key, new Cached(fresh, now.plusSeconds(ttlSeconds)));
        return fresh;
    }

    @Override
    public Map<String, Long> stats() {
        return Map.of("cacheHits", hits.sum(), "cacheMisses", misses.sum());
    }

    private record Cached(WeatherSnapshot snapshot, Instant expiresAt) {
    }
}
