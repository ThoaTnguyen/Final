package edu.cs5800.courier.order.infrastructure;

import edu.cs5800.courier.order.domain.DeliveryOrder;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(DeliveryOrder order);

    Optional<DeliveryOrder> findById(String id);

    List<DeliveryOrder> findAll();
}
