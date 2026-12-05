package edu.cs5800.courier.order.config;

import edu.cs5800.courier.order.domain.chain.OrderHandler;
import edu.cs5800.courier.order.domain.chain.OrderValidation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderConfig {

    @Bean
    OrderHandler orderValidationChain() {
        return OrderValidation.chain();
    }
}
