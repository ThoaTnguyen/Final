package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderValidationTest {

    private final OrderHandler chain = OrderValidation.chain();

    @Test
    void rejectsMoreThanSixItems() {
        assertThatThrownBy(() -> chain.handle(order(7, "Pho Bac", 47.61, -122.33)))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("6 items");
    }

    @Test
    void rejectsARestaurantThatIsNotAPartner() {
        assertThatThrownBy(() -> chain.handle(order(2, "Unknown Cafe", 47.61, -122.33)))
                .hasMessageContaining("partner list");
    }

    @Test
    void rejectsADropoffOutsideSeattle() {
        assertThatThrownBy(() -> chain.handle(order(2, "Pho Bac", 40.71, -74.00)))
                .hasMessageContaining("Seattle");
    }

    private DeliveryOrder order(int items, String restaurant, double lat, double lon) {
        return DeliveryOrder.builder()
                .customerName("Grace")
                .restaurant(restaurant)
                .itemCount(items)
                .dropoffLatitude(lat)
                .dropoffLongitude(lon)
                .build();
    }
}
