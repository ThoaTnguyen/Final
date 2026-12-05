package edu.cs5800.courier.dispatch.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;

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
