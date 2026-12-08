package edu.cs5800.courier.dispatch.messaging;

import edu.cs5800.courier.messaging.AbstractJsonListener;
import edu.cs5800.courier.messaging.OrderPlacedMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AbstractJsonListenerTest {

    @Test
    void templateRunsBeforeHandleThenAfter() throws Exception {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        List<String> trace = new ArrayList<>();
        AbstractJsonListener<OrderPlacedMessage> listener = new AbstractJsonListener<>(mapper, OrderPlacedMessage.class) {
            @Override
            protected void beforeHandle(OrderPlacedMessage message) {
                trace.add("before:" + message.orderId());
            }

            @Override
            protected void handle(OrderPlacedMessage message) {
                trace.add("handle");
            }

            @Override
            protected void afterHandle(OrderPlacedMessage message) {
                trace.add("after");
            }
        };
        OrderPlacedMessage message = new OrderPlacedMessage(
                "ord-9", "Ada", "Pho Bac", 47.6, -122.3, 1, "WEATHER", Instant.parse("2026-12-04T18:00:00Z"));
        listener.receive(mapper.writeValueAsString(message));
        assertThat(trace).containsExactly("before:ord-9", "handle", "after");
    }

    @Test
    void unreadablePayloadIsRejectedBeforeHandle() {
        AbstractJsonListener<OrderPlacedMessage> listener = new AbstractJsonListener<>(new ObjectMapper(), OrderPlacedMessage.class) {
            @Override
            protected void handle(OrderPlacedMessage message) {
                throw new AssertionError("handle should not run");
            }
        };
        assertThatThrownBy(() -> listener.receive("{")).isInstanceOf(IllegalArgumentException.class);
    }
}
