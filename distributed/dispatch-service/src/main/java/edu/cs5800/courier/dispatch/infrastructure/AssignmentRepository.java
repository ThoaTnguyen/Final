package edu.cs5800.courier.dispatch.infrastructure;

import edu.cs5800.courier.dispatch.domain.Assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository {
    void save(Assignment assignment);

    Optional<Assignment> findByOrderId(String orderId);

    List<Assignment> findAll();
}
