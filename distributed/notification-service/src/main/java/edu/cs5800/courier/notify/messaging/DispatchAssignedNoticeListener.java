package edu.cs5800.courier.notify.messaging;

import edu.cs5800.courier.messaging.AbstractJsonListener;
import edu.cs5800.courier.messaging.DispatchAssignedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cs5800.courier.notify.domain.Notification;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DispatchAssignedNoticeListener extends AbstractJsonListener<DispatchAssignedMessage> {

    private final NotificationBoard board;

    public DispatchAssignedNoticeListener(ObjectMapper mapper, NotificationBoard board) {
        super(mapper, DispatchAssignedMessage.class);
        this.board = board;
    }

    @RabbitListener(queues = RabbitNames.ASSIGNED_QUEUE)
    public void onMessage(String body) {
        receive(body);
    }

    @Override
    protected void handle(DispatchAssignedMessage message) {
        board.post(new Notification(
                "DISPATCH_ASSIGNED",
                message.orderId(),
                message.courierName() + " (" + message.vehicle() + ") assigned via " + message.strategy()
                        + ". Weather: " + message.weatherSummary(),
                message.assignedAt()));
    }
}
