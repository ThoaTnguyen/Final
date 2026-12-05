package edu.cs5800.courier.order.domain.chain;

public final class OrderValidation {

    private OrderValidation() {
    }

    public static OrderHandler chain() {
        OrderHandler head = new ItemCountHandler();
        head.link(new RestaurantHandler()).link(new ServiceAreaHandler());
        return head;
    }
}
