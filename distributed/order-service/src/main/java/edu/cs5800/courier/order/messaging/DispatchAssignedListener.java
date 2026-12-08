package edu.cs5800.courier.order.messaging;

import edu.cs5800.courier.messaging.AbstractJsonListener;
import edu.cs5800.courier.messaging.DispatchAssignedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cs5800.courier.order.infrastructure.OrderRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DispatchAssignedListener extends AbstractJsonListener<DispatchAssignedMessage> {

    private final OrderRepository orders;

    public DispatchAssignedListener(ObjectMapper mapper, OrderRepository orders) {
        super(mapper, DispatchAssignedMessage.class);
        this.orders = orders;
    }

    @RabbitListener(queues = RabbitNames.ASSIGNMENT_QUEUE)
    public void onMessage(String body) {
        receive(body);
    }

    @Override
    protected void handle(DispatchAssignedMessage message) {
        orders.findById(message.orderId()).ifPresent(order -> order.assign(message.courierId(), message.courierName()));
    }
}
