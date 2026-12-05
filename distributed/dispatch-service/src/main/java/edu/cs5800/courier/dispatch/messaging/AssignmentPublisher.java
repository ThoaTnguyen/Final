package edu.cs5800.courier.dispatch.messaging;

public interface AssignmentPublisher {
    void publish(DispatchAssignedMessage message);
}
