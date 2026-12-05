package edu.cs5800.library.web;

import edu.cs5800.library.application.command.CommandProcessor;
import edu.cs5800.library.infrastructure.AdjustableClock;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Desk clock and the command history.")
public class AdminController {

    private final AdjustableClock clock;
    private final CommandProcessor processor;

    public AdminController(AdjustableClock clock, CommandProcessor processor) {
        this.clock = clock;
        this.processor = processor;
    }

    @GetMapping("/clock")
    @Operation(summary = "Read the desk date")
    public Map<String, String> today() {
        return Map.of("today", clock.today().toString());
    }

    @PostMapping("/clock/advance")
    @Operation(summary = "Move the clock forward", description = "10 days makes a 7-day guest loan overdue. The clock cannot move backward.")
    public Map<String, String> advance(@Parameter(example = "10") @RequestParam long days) {
        clock.advanceDays(days);
        return Map.of("today", clock.today().toString());
    }

    @GetMapping("/commands")
    @Operation(summary = "Command history", description = "Each checkout, return, renew, and hold, marked OK or FAILED.")
    public List<String> commands() {
        return processor.history();
    }
}
