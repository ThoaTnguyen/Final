package edu.cs5800.library.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Home", description = "Short index of the API. The clickable tester is /swagger-ui.html.")
public class HomeController {

    @GetMapping("/")
    @Operation(summary = "API index")
    public Map<String, Object> home() {
        return Map.of(
                "application", "Shelfwise Library Circulation",
                "part", 1,
                "style", "monolith",
                "endpoints", List.of(
                        "/api/patrons",
                        "/api/books",
                        "/api/copies",
                        "/api/policies",
                        "/api/loans",
                        "/api/holds",
                        "/api/audit",
                        "/api/notices",
                        "/api/reports/overdue",
                        "/api/reports/activity",
                        "/api/admin/commands"));
    }
}
