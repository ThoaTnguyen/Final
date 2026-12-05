package edu.cs5800.courier.order.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "application", "Nimbus Courier Order Service",
                "part", 2,
                "style", "distributed",
                "endpoints", List.of("POST /api/orders", "GET /api/orders", "GET /api/orders/{id}"));
    }
}
