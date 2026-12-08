package edu.cs5800.courier.order.messaging;

import edu.cs5800.courier.messaging.OrderPlacedMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("test")
public class InMemoryOrderPublisher implements OrderPublisher {

    private final List<OrderPlacedMessage> messages = new ArrayList<>();

    @Override
    public synchronized void publishPlaced(OrderPlacedMessage message) {
        messages.add(message);
    }

    public synchronized List<OrderPlacedMessage> messages() {
        return List.copyOf(messages);
    }
}
