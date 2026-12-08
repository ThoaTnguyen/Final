package edu.cs5800.courier.order.config;

import edu.cs5800.courier.order.domain.chain.OrderHandler;
import edu.cs5800.courier.order.domain.chain.OrderValidation;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OrderRulesProperties.class)
public class OrderConfig {

    @Bean
    OrderHandler orderValidationChain(OrderRulesProperties rules) {
        return OrderValidation.chain(
                rules.getMinLatitude(),
                rules.getMaxLatitude(),
                rules.getMinLongitude(),
                rules.getMaxLongitude(),
                rules.getPartners());
    }
}
