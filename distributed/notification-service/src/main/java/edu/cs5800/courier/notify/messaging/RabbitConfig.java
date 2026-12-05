package edu.cs5800.courier.notify.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Qualifier;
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
    Queue notifyOrderQueue() {
        return new Queue(RabbitNames.ORDER_QUEUE, true);
    }

    @Bean
    Queue notifyAssignedQueue() {
        return new Queue(RabbitNames.ASSIGNED_QUEUE, true);
    }

    @Bean
    Binding notifyOrderBinding(@Qualifier("notifyOrderQueue") Queue queue, TopicExchange courierExchange) {
        return BindingBuilder.bind(queue).to(courierExchange).with(RabbitNames.ORDER_PLACED);
    }

    @Bean
    Binding notifyAssignedBinding(@Qualifier("notifyAssignedQueue") Queue queue, TopicExchange courierExchange) {
        return BindingBuilder.bind(queue).to(courierExchange).with(RabbitNames.DISPATCH_ASSIGNED);
    }
}
