package edu.cs5800.courier.dispatch.messaging;

import edu.cs5800.courier.messaging.DispatchAssignedMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("test")
public class InMemoryAssignmentPublisher implements AssignmentPublisher {

    private final List<DispatchAssignedMessage> messages = new ArrayList<>();

    @Override
    public synchronized void publish(DispatchAssignedMessage message) {
        messages.add(message);
    }

    public synchronized List<DispatchAssignedMessage> messages() {
        return List.copyOf(messages);
    }
}
