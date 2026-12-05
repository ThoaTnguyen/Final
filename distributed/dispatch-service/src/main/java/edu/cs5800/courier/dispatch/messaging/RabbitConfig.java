package edu.cs5800.courier.dispatch.messaging;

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
    Queue orderQueue() {
        return new Queue(RabbitNames.ORDER_QUEUE, true);
    }

    @Bean
    Binding orderBinding(Queue orderQueue, TopicExchange courierExchange) {
        return BindingBuilder.bind(orderQueue).to(courierExchange).with(RabbitNames.ORDER_PLACED);
    }
}
