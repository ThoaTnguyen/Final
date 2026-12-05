package edu.cs5800.courier.order.domain;

public class OrderException extends RuntimeException {

    private final int status;

    public OrderException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
