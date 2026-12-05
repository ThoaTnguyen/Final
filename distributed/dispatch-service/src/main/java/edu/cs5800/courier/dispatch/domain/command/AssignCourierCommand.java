package edu.cs5800.courier.dispatch.domain.command;

import edu.cs5800.courier.dispatch.domain.Assignment;
import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.strategy.CourierSelectionStrategy;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.dispatch.infrastructure.AssignmentRepository;
import edu.cs5800.courier.dispatch.infrastructure.CourierRoster;
import edu.cs5800.courier.dispatch.messaging.AssignmentPublisher;
import edu.cs5800.courier.dispatch.messaging.DispatchAssignedMessage;
import edu.cs5800.courier.dispatch.messaging.OrderPlacedMessage;

import java.time.Instant;

/** Command: assigning a courier is one executable request with a name in the processor history. */
public final class AssignCourierCommand implements DispatchCommand<Assignment> {

    private final OrderPlacedMessage order;
    private final CourierSelectionStrategy strategy;
    private final WeatherSnapshot weather;
    private final String strategyName;
    private final CourierRoster roster;
    private final AssignmentRepository assignments;
    private final AssignmentPublisher publisher;

    public AssignCourierCommand(
            OrderPlacedMessage order,
            CourierSelectionStrategy strategy,
            WeatherSnapshot weather,
            String strategyName,
            CourierRoster roster,
            AssignmentRepository assignments,
            AssignmentPublisher publisher
    ) {
        this.order = order;
        this.strategy = strategy;
        this.weather = weather;
        this.strategyName = strategyName;
        this.roster = roster;
        this.assignments = assignments;
        this.publisher = publisher;
    }

    @Override
    public String name() {
        return "assign " + order.orderId() + " via " + strategyName;
    }

    @Override
    public Assignment execute() {
        Courier courier = strategy.select(roster.available(), weather);
        courier.incrementLoad();
        Assignment assignment = new Assignment(
                order.orderId(),
                courier.id(),
                courier.name(),
                courier.vehicle().name(),
                strategyName,
                weather.summary(),
                Instant.now());
        assignments.save(assignment);
        publisher.publish(new DispatchAssignedMessage(
                assignment.orderId(),
                assignment.courierId(),
                assignment.courierName(),
                assignment.vehicle(),
                assignment.strategy(),
                assignment.weatherSummary(),
                assignment.assignedAt()));
        return assignment;
    }
}
