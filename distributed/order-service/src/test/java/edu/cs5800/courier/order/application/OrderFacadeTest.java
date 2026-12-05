package edu.cs5800.courier.order.application;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.Priority;
import edu.cs5800.courier.order.domain.chain.OrderValidation;
import edu.cs5800.courier.order.infrastructure.InMemoryOrderRepository;
import edu.cs5800.courier.order.messaging.OrderPlacedMessage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderFacadeTest {

    @Test
    void placeSavesTheOrderAndPublishesTheWireMessage() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();
        List<OrderPlacedMessage> published = new ArrayList<>();
        OrderFacade facade = new OrderFacade(repository, OrderValidation.chain(), published::add);

        DeliveryOrder order = facade.place("Grace Hopper", "Pho Bac", 47.61, -122.33, 2, Priority.WEATHER);

        assertThat(order.id()).startsWith("ord-");
        assertThat(repository.findById(order.id())).isPresent();
        assertThat(published).hasSize(1);
        assertThat(published.getFirst().orderId()).isEqualTo(order.id());
        assertThat(published.getFirst().priority()).isEqualTo("WEATHER");
        assertThat(published.getFirst().restaurant()).isEqualTo("Pho Bac");
    }
}
