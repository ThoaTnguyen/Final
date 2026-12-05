package edu.cs5800.courier.dispatch.application;

import edu.cs5800.courier.dispatch.domain.Assignment;
import edu.cs5800.courier.dispatch.domain.command.CommandProcessor;
import edu.cs5800.courier.dispatch.domain.strategy.FastestAvailableSelection;
import edu.cs5800.courier.dispatch.domain.strategy.WeatherAwareSelection;
import edu.cs5800.courier.dispatch.domain.weather.WeatherException;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.dispatch.infrastructure.CourierRoster;
import edu.cs5800.courier.dispatch.infrastructure.InMemoryAssignmentRepository;
import edu.cs5800.courier.dispatch.messaging.DispatchAssignedMessage;
import edu.cs5800.courier.dispatch.messaging.OrderPlacedMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DispatchFacadeTest {

    private final List<DispatchAssignedMessage> published = new ArrayList<>();

    @Test
    void rainAssignsACarAndPublishesTheAssignment() {
        Assignment assignment = facade((lat, lon) -> WeatherSnapshot.live(8, 2, 10, 61)).handle(order("WEATHER"));
        assertThat(assignment.courierId()).isEqualTo("car-cy");
        assertThat(assignment.strategy()).isEqualTo("WEATHER_AWARE");
        assertThat(published).hasSize(1);
        assertThat(published.getFirst().vehicle()).isEqualTo("CAR");
    }

    @Test
    void speedSkipsTheWeatherCall() {
        Assignment assignment = facade((lat, lon) -> {
            throw new AssertionError("weather should not be called");
        }).handle(order("SPEED"));
        assertThat(assignment.strategy()).isEqualTo("FASTEST");
        assertThat(assignment.courierId()).isEqualTo("bike-amy");
        assertThat(assignment.weatherSummary()).isEqualTo("not consulted");
    }

    @Test
    void weatherOutageFallsBackToACar() {
        Assignment assignment = facade((lat, lon) -> {
            throw new WeatherException("down");
        }).handle(order("WEATHER"));
        assertThat(assignment.strategy()).isEqualTo("WEATHER_FALLBACK");
        assertThat(assignment.courierId()).isEqualTo("car-cy");
    }

    private DispatchFacade facade(edu.cs5800.courier.dispatch.domain.weather.WeatherPort weather) {
        published.clear();
        return new DispatchFacade(
                weather,
                new WeatherAwareSelection(),
                new FastestAvailableSelection(),
                new CourierRoster(),
                new InMemoryAssignmentRepository(),
                published::add,
                new CommandProcessor());
    }

    private OrderPlacedMessage order(String priority) {
        return new OrderPlacedMessage("ord-1", "Grace", "Pho Bac", 47.61, -122.33, 2, priority, Instant.parse("2026-12-04T18:00:00Z"));
    }
}
