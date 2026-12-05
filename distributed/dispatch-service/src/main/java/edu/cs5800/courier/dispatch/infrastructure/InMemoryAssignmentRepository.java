package edu.cs5800.courier.dispatch.infrastructure;

import edu.cs5800.courier.dispatch.domain.Assignment;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryAssignmentRepository implements AssignmentRepository {

    private final ConcurrentHashMap<String, Assignment> store = new ConcurrentHashMap<>();

    @Override
    public void save(Assignment assignment) {
        store.put(assignment.orderId(), assignment);
    }

    @Override
    public Optional<Assignment> findByOrderId(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }

    @Override
    public List<Assignment> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Assignment::orderId)).toList();
    }
}
