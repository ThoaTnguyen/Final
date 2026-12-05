package edu.cs5800.courier.dispatch.domain.strategy;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.dispatch.infrastructure.CourierRoster;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CourierSelectionStrategyTest {

    @Test
    void clearWeatherPrefersTheLeastLoadedBike() {
        Courier chosen = new WeatherAwareSelection().select(new CourierRoster().available(), WeatherSnapshot.live(12, 0, 10, 1));
        assertThat(chosen.id()).isEqualTo("bike-amy");
    }

    @Test
    void rainPrefersTheLeastLoadedCar() {
        Courier chosen = new WeatherAwareSelection().select(new CourierRoster().available(), WeatherSnapshot.live(8, 2.0, 10, 61));
        assertThat(chosen.id()).isEqualTo("car-cy");
    }

    @Test
    void fastestIgnoresTheStorm() {
        Courier chosen = new FastestAvailableSelection().select(new CourierRoster().available(), WeatherSnapshot.live(8, 5, 50, 95));
        assertThat(chosen.id()).isEqualTo("bike-amy");
    }
}
