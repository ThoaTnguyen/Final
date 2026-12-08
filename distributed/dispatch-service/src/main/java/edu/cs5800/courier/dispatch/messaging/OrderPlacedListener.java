package edu.cs5800.courier.dispatch.messaging;

import edu.cs5800.courier.messaging.AbstractJsonListener;
import edu.cs5800.courier.messaging.OrderPlacedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cs5800.courier.dispatch.application.DispatchFacade;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class OrderPlacedListener extends AbstractJsonListener<OrderPlacedMessage> {

    private final DispatchFacade facade;

    public OrderPlacedListener(ObjectMapper mapper, DispatchFacade facade) {
        super(mapper, OrderPlacedMessage.class);
        this.facade = facade;
    }

    @RabbitListener(queues = RabbitNames.ORDER_QUEUE)
    public void onMessage(String body) {
        receive(body);
    }

    @Override
    protected void handle(OrderPlacedMessage message) {
        facade.handle(message);
    }
}
