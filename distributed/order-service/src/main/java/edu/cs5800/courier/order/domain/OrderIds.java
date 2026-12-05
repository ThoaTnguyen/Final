package edu.cs5800.courier.order.domain;

import java.util.concurrent.atomic.AtomicLong;

/** Singleton: one id sequence inside the order-service process. */
public enum OrderIds {
    INSTANCE;

    private final AtomicLong sequence = new AtomicLong(1);

    public String next() {
        return "ord-" + sequence.getAndIncrement();
    }
}
