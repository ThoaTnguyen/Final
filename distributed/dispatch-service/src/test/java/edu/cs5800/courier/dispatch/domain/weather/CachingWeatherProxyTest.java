package edu.cs5800.courier.dispatch.domain.weather;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class CachingWeatherProxyTest {

    @Test
    void secondLookupInsideTheTtlIsAHit() {
        AtomicInteger calls = new AtomicInteger();
        WeatherPort delegate = (lat, lon) -> {
            calls.incrementAndGet();
            return WeatherSnapshot.live(10, 0, 5, 1);
        };
        Instant[] now = {Instant.parse("2026-12-01T00:00:00Z")};
        CachingWeatherProxy proxy = new CachingWeatherProxy(delegate, () -> now[0], 300);

        proxy.current(47.609, -122.333);
        proxy.current(47.611, -122.331);
        assertThat(calls).hasValue(1);
        assertThat(proxy.stats()).containsEntry("cacheHits", 1L).containsEntry("cacheMisses", 1L);

        now[0] = now[0].plusSeconds(301);
        proxy.current(47.609, -122.333);
        assertThat(calls).hasValue(2);
    }
}
