package edu.cs5800.courier.order.messaging;

import edu.cs5800.courier.messaging.OrderPlacedMessage;

public interface OrderPublisher {
    void publishPlaced(OrderPlacedMessage message);
}
