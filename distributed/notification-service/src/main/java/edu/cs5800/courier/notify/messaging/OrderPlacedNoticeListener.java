package edu.cs5800.courier.notify.messaging;

import edu.cs5800.courier.messaging.AbstractJsonListener;
import edu.cs5800.courier.messaging.OrderPlacedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cs5800.courier.notify.domain.Notification;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class OrderPlacedNoticeListener extends AbstractJsonListener<OrderPlacedMessage> {

    private final NotificationBoard board;

    public OrderPlacedNoticeListener(ObjectMapper mapper, NotificationBoard board) {
        super(mapper, OrderPlacedMessage.class);
        this.board = board;
    }

    @RabbitListener(queues = RabbitNames.ORDER_QUEUE)
    public void onMessage(String body) {
        receive(body);
    }

    @Override
    protected void handle(OrderPlacedMessage message) {
        board.post(new Notification(
                "ORDER_PLACED",
                message.orderId(),
                message.customerName() + " ordered from " + message.restaurant(),
                message.placedAt()));
    }
}
