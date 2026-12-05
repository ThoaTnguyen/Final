package edu.cs5800.courier.order.messaging;

public interface OrderPublisher {
    void publishPlaced(OrderPlacedMessage message);
}
