package edu.cs5800.courier.dispatch.web;

import edu.cs5800.courier.dispatch.domain.Assignment;
import edu.cs5800.courier.dispatch.domain.DispatchException;
import edu.cs5800.courier.dispatch.domain.command.CommandProcessor;
import edu.cs5800.courier.dispatch.domain.weather.WeatherDiagnostics;
import edu.cs5800.courier.dispatch.domain.weather.WeatherPort;
import edu.cs5800.courier.dispatch.infrastructure.AssignmentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class DispatchController {

    private final AssignmentRepository assignments;
    private final WeatherPort weatherPort;
    private final CommandProcessor processor;

    public DispatchController(AssignmentRepository assignments, WeatherPort weatherPort, CommandProcessor processor) {
        this.assignments = assignments;
        this.weatherPort = weatherPort;
        this.processor = processor;
    }

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "application", "Nimbus Courier Dispatch Service",
                "part", 2,
                "publicApi", "https://api.open-meteo.com/v1/forecast",
                "endpoints", List.of("/api/assignments", "/api/weather/stats", "/api/commands"));
    }

    @GetMapping("/api/assignments")
    public List<Assignment> list() {
        return assignments.findAll();
    }

    @GetMapping("/api/assignments/{orderId}")
    public Assignment one(@PathVariable String orderId) {
        return assignments.findByOrderId(orderId)
                .orElseThrow(() -> new DispatchException("No assignment for " + orderId));
    }

    @GetMapping("/api/weather/stats")
    public Map<String, Long> stats() {
        if (weatherPort instanceof WeatherDiagnostics diagnostics) {
            return diagnostics.stats();
        }
        return Map.of();
    }

    @GetMapping("/api/commands")
    public List<String> commands() {
        return processor.history();
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(DispatchException.class)
    public org.springframework.http.ResponseEntity<Map<String, String>> missing(DispatchException ex) {
        return org.springframework.http.ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }
}
