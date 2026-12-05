package edu.cs5800.courier.notify.messaging;

public final class RabbitNames {
    public static final String EXCHANGE = "courier.topic";
    public static final String ORDER_PLACED = "order.placed";
    public static final String DISPATCH_ASSIGNED = "dispatch.assigned";
    public static final String ORDER_QUEUE = "notify.order.placed";
    public static final String ASSIGNED_QUEUE = "notify.dispatch.assigned";

    private RabbitNames() {
    }
}
