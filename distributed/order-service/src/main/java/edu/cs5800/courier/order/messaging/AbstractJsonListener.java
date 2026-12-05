package edu.cs5800.courier.order.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Template Method: {@link #receive(String)} is the fixed algorithm
 * (deserialize, before, handle, after). Subclasses implement {@link #handle(Object)}.
 */
public abstract class AbstractJsonListener<T> {

    private final ObjectMapper mapper;
    private final Class<T> type;

    protected AbstractJsonListener(ObjectMapper mapper, Class<T> type) {
        this.mapper = mapper;
        this.type = type;
    }

    public final void receive(String body) {
        T message = deserialize(body);
        beforeHandle(message);
        handle(message);
        afterHandle(message);
    }

    private T deserialize(String body) {
        try {
            return mapper.readValue(body, type);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Unreadable message", ex);
        }
    }

    protected void beforeHandle(T message) {
    }

    protected void afterHandle(T message) {
    }

    protected abstract void handle(T message);
}
