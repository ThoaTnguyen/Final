package edu.cs5800.courier.order.web;

import edu.cs5800.courier.order.application.OrderFacade;
import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;
import edu.cs5800.courier.order.infrastructure.OrderRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderFacade facade;
    private final OrderRepository orders;

    public OrderController(OrderFacade facade, OrderRepository orders) {
        this.facade = facade;
        this.orders = orders;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@Valid @RequestBody PlaceOrderRequest request) {
        DeliveryOrder order = facade.place(
                request.customerName(),
                request.restaurant(),
                request.dropoffLatitude(),
                request.dropoffLongitude(),
                request.itemCount(),
                request.priority());
        return OrderResponse.of(order);
    }

    @GetMapping("/orders")
    public List<OrderResponse> list() {
        return orders.findAll().stream().map(OrderResponse::of).toList();
    }

    @GetMapping("/orders/{id}")
    public OrderResponse one(@PathVariable String id) {
        return orders.findById(id).map(OrderResponse::of)
                .orElseThrow(() -> new OrderException(404, "Order not found"));
    }

    public record OrderResponse(
            String id,
            String customerName,
            String restaurant,
            double dropoffLatitude,
            double dropoffLongitude,
            int itemCount,
            String priority,
            String status,
            String courierId,
            String courierName,
            Instant placedAt
    ) {
        static OrderResponse of(DeliveryOrder order) {
            return new OrderResponse(
                    order.id(),
                    order.customerName(),
                    order.restaurant(),
                    order.dropoffLatitude(),
                    order.dropoffLongitude(),
                    order.itemCount(),
                    order.priority().name(),
                    order.status().name(),
                    order.courierId(),
                    order.courierName(),
                    order.placedAt());
        }
    }
}
