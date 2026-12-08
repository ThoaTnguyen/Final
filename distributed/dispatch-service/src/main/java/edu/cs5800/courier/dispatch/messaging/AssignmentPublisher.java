package edu.cs5800.courier.dispatch.messaging;

import edu.cs5800.courier.messaging.DispatchAssignedMessage;

public interface AssignmentPublisher {
    void publish(DispatchAssignedMessage message);
}
