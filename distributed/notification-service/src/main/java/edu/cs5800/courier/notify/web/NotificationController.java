package edu.cs5800.courier.notify.web;

import edu.cs5800.courier.notify.domain.MetricsObserver;
import edu.cs5800.courier.notify.domain.Notification;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import edu.cs5800.courier.notify.domain.TranscriptObserver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class NotificationController {

    private final NotificationBoard board;
    private final MetricsObserver metrics;
    private final TranscriptObserver transcript;

    public NotificationController(NotificationBoard board, MetricsObserver metrics, TranscriptObserver transcript) {
        this.board = board;
        this.metrics = metrics;
        this.transcript = transcript;
    }

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "application", "Nimbus Courier Notification Service",
                "part", 2,
                "endpoints", List.of("/api/notifications", "/api/notifications/metrics", "/api/notifications/transcript"));
    }

    @GetMapping("/api/notifications")
    public List<Notification> list() {
        return board.all();
    }

    @GetMapping("/api/notifications/metrics")
    public Map<String, Long> metrics() {
        return metrics.snapshot();
    }

    @GetMapping(value = "/api/notifications/transcript", produces = "text/plain")
    public String transcript() {
        return String.join("\n", transcript.lines());
    }
}
