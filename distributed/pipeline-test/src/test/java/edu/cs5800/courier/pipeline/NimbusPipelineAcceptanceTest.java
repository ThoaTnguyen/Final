package edu.cs5800.courier.pipeline;

import edu.cs5800.courier.dispatch.application.DispatchFacade;
import edu.cs5800.courier.dispatch.domain.command.CommandProcessor;
import edu.cs5800.courier.dispatch.domain.strategy.FastestAvailableSelection;
import edu.cs5800.courier.dispatch.domain.strategy.WeatherAwareSelection;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.dispatch.infrastructure.CourierRoster;
import edu.cs5800.courier.dispatch.infrastructure.InMemoryAssignmentRepository;
import edu.cs5800.courier.notify.domain.MetricsObserver;
import edu.cs5800.courier.notify.domain.Notification;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import edu.cs5800.courier.notify.domain.TranscriptObserver;
import edu.cs5800.courier.order.application.OrderFacade;
import edu.cs5800.courier.order.domain.Priority;
import edu.cs5800.courier.order.domain.chain.OrderValidation;
import edu.cs5800.courier.order.infrastructure.InMemoryOrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance test of the distributed use case without a live broker.
 * The production path swaps these in-memory publishers for RabbitMQ adapters.
 */
class NimbusPipelineAcceptanceTest {

    @Test
    void aPlacedOrderIsAssignedFromTheWeatherAndBothEventsAreNoticed() {
        InMemoryOrderRepository orders = new InMemoryOrderRepository();
        MetricsObserver metrics = new MetricsObserver();
        TranscriptObserver transcript = new TranscriptObserver();
        NotificationBoard board = new NotificationBoard(List.of(metrics, transcript));

        DispatchFacade dispatch = new DispatchFacade(
                (lat, lon) -> WeatherSnapshot.live(7, 3.0, 12, 63),
                new WeatherAwareSelection(),
                new FastestAvailableSelection(),
                new CourierRoster(),
                new InMemoryAssignmentRepository(),
                message -> {
                    orders.findById(message.orderId())
                            .ifPresent(order -> order.assign(message.courierId(), message.courierName()));
                    board.post(new Notification(
                            "DISPATCH_ASSIGNED",
                            message.orderId(),
                            message.courierName() + " assigned",
                            message.assignedAt()));
                },
                new CommandProcessor());

        OrderFacade orderFacade = new OrderFacade(orders, OrderValidation.chain(), message -> {
            board.post(new Notification("ORDER_PLACED", message.orderId(), message.customerName() + " ordered", message.placedAt()));
            // Each service owns its message type. The fields are the broker contract; the classes are not shared.
            dispatch.handle(new edu.cs5800.courier.dispatch.messaging.OrderPlacedMessage(
                    message.orderId(),
                    message.customerName(),
                    message.restaurant(),
                    message.dropoffLatitude(),
                    message.dropoffLongitude(),
                    message.itemCount(),
                    message.priority(),
                    message.placedAt()));
        });

        var order = orderFacade.place("Grace Hopper", "Pike Place Chowder", 47.6097, -122.3422, 2, Priority.WEATHER);

        assertThat(orders.findById(order.id()).orElseThrow().status().name()).isEqualTo("ASSIGNED");
        assertThat(orders.findById(order.id()).orElseThrow().courierId()).isEqualTo("car-cy");
        assertThat(board.all()).extracting(Notification::type).containsExactly("ORDER_PLACED", "DISPATCH_ASSIGNED");
        assertThat(metrics.snapshot()).containsEntry("ORDER_PLACED", 1L).containsEntry("DISPATCH_ASSIGNED", 1L);
        assertThat(transcript.lines()).hasSize(2);
    }
}
