package edu.cs5800.courier.dispatch.application;

import edu.cs5800.courier.dispatch.domain.Assignment;
import edu.cs5800.courier.dispatch.domain.command.AssignCourierCommand;
import edu.cs5800.courier.dispatch.domain.command.CommandProcessor;
import edu.cs5800.courier.dispatch.domain.strategy.CourierSelectionStrategy;
import edu.cs5800.courier.dispatch.domain.weather.WeatherException;
import edu.cs5800.courier.dispatch.domain.weather.WeatherPort;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.dispatch.infrastructure.AssignmentRepository;
import edu.cs5800.courier.dispatch.infrastructure.CourierRoster;
import edu.cs5800.courier.dispatch.messaging.AssignmentPublisher;
import edu.cs5800.courier.dispatch.messaging.OrderPlacedMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Facade: one entry for "an order was placed". It chooses a strategy, then runs the assign command.
 */
@Service
public class DispatchFacade {

    private final WeatherPort weatherPort;
    private final CourierSelectionStrategy weatherAware;
    private final CourierSelectionStrategy fastest;
    private final CourierRoster roster;
    private final AssignmentRepository assignments;
    private final AssignmentPublisher publisher;
    private final CommandProcessor processor;

    public DispatchFacade(
            WeatherPort weatherPort,
            @Qualifier("weatherAware") CourierSelectionStrategy weatherAware,
            @Qualifier("fastest") CourierSelectionStrategy fastest,
            CourierRoster roster,
            AssignmentRepository assignments,
            AssignmentPublisher publisher,
            CommandProcessor processor
    ) {
        this.weatherPort = weatherPort;
        this.weatherAware = weatherAware;
        this.fastest = fastest;
        this.roster = roster;
        this.assignments = assignments;
        this.publisher = publisher;
        this.processor = processor;
    }

    public Assignment handle(OrderPlacedMessage message) {
        return assignments.findByOrderId(message.orderId()).orElseGet(() -> assign(message));
    }

    private Assignment assign(OrderPlacedMessage message) {
        if ("SPEED".equals(message.priority())) {
            return run(message, fastest, WeatherSnapshot.notConsulted(), "FASTEST");
        }
        try {
            WeatherSnapshot weather = weatherPort.current(message.dropoffLatitude(), message.dropoffLongitude());
            return run(message, weatherAware, weather, "WEATHER_AWARE");
        } catch (WeatherException ex) {
            return run(message, weatherAware, WeatherSnapshot.unavailable(), "WEATHER_FALLBACK");
        }
    }

    private Assignment run(
            OrderPlacedMessage message,
            CourierSelectionStrategy strategy,
            WeatherSnapshot weather,
            String strategyName
    ) {
        return processor.run(new AssignCourierCommand(
                message, strategy, weather, strategyName, roster, assignments, publisher));
    }
}
