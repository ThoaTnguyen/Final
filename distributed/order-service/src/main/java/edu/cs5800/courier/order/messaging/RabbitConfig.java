package edu.cs5800.courier.order.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class RabbitConfig {

    @Bean
    TopicExchange courierExchange() {
        return new TopicExchange(RabbitNames.EXCHANGE, true, false);
    }

    @Bean
    Queue assignmentQueue() {
        return new Queue(RabbitNames.ASSIGNMENT_QUEUE, true);
    }

    @Bean
    Binding assignmentBinding(Queue assignmentQueue, TopicExchange courierExchange) {
        return BindingBuilder.bind(assignmentQueue).to(courierExchange).with(RabbitNames.DISPATCH_ASSIGNED);
    }
}
