package edu.cs5800.courier.dispatch.messaging;

import edu.cs5800.courier.messaging.DispatchAssignedMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class RabbitAssignmentPublisher implements AssignmentPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    public RabbitAssignmentPublisher(RabbitTemplate rabbitTemplate, ObjectMapper mapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.mapper = mapper;
    }

    @Override
    public void publish(DispatchAssignedMessage message) {
        try {
            rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.DISPATCH_ASSIGNED, mapper.writeValueAsString(message));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize assignment", ex);
        }
    }
}
