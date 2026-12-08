package edu.cs5800.courier.order.messaging;

import edu.cs5800.courier.messaging.OrderPlacedMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Adapter: turns an in-process publish into a RabbitMQ topic message. */
@Component
@Profile("!test")
public class RabbitOrderPublisher implements OrderPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    public RabbitOrderPublisher(RabbitTemplate rabbitTemplate, ObjectMapper mapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.mapper = mapper;
    }

    @Override
    public void publishPlaced(OrderPlacedMessage message) {
        try {
            rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.ORDER_PLACED, mapper.writeValueAsString(message));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize order message", ex);
        }
    }
}
