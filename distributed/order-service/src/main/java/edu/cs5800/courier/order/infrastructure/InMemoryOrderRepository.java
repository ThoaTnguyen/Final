package edu.cs5800.courier.order.infrastructure;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentHashMap<String, DeliveryOrder> store = new ConcurrentHashMap<>();

    @Override
    public void save(DeliveryOrder order) {
        store.put(order.id(), order);
    }

    @Override
    public Optional<DeliveryOrder> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<DeliveryOrder> findAll() {
        return store.values().stream().sorted(Comparator.comparing(DeliveryOrder::id)).toList();
    }
}
