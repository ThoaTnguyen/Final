package edu.cs5800.courier.order.application;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.Priority;
import edu.cs5800.courier.order.domain.chain.OrderHandler;
import edu.cs5800.courier.order.infrastructure.OrderRepository;
import edu.cs5800.courier.messaging.OrderPlacedMessage;
import edu.cs5800.courier.order.messaging.OrderPublisher;
import org.springframework.stereotype.Service;

/** Facade for the order service: build, validate, store, and publish. The controller stays thin. */
@Service
public class OrderFacade {

    private final OrderRepository orders;
    private final OrderHandler validation;
    private final OrderPublisher publisher;

    public OrderFacade(OrderRepository orders, OrderHandler validation, OrderPublisher publisher) {
        this.orders = orders;
        this.validation = validation;
        this.publisher = publisher;
    }

    public DeliveryOrder place(
            String customerName,
            String restaurant,
            double latitude,
            double longitude,
            int itemCount,
            Priority priority
    ) {
        DeliveryOrder order = DeliveryOrder.builder()
                .customerName(customerName)
                .restaurant(restaurant)
                .dropoffLatitude(latitude)
                .dropoffLongitude(longitude)
                .itemCount(itemCount)
                .priority(priority)
                .build();
        validation.handle(order);
        orders.save(order);
        publisher.publishPlaced(new OrderPlacedMessage(
                order.id(),
                order.customerName(),
                order.restaurant(),
                order.dropoffLatitude(),
                order.dropoffLongitude(),
                order.itemCount(),
                order.priority().name(),
                order.placedAt()));
        return order;
    }
}
