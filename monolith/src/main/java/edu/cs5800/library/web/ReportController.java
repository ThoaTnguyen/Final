package edu.cs5800.library.web;

import edu.cs5800.library.application.CatalogService;
import edu.cs5800.library.application.view.PolicyView;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.factory.MembershipPolicyFactory;
import edu.cs5800.library.domain.observer.PatronNoticeObserver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Reports", description = "Membership rules, audit log, notices, and printed reports.")
public class ReportController {

    private final CatalogService catalog;

    public ReportController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/policies")
    @Operation(summary = "List membership rules", description = "Student, faculty, and guest loan limits and fine strategies.")
    public List<PolicyView> policies() {
        return Arrays.stream(MembershipType.values())
                .map(type -> PolicyView.of(MembershipPolicyFactory.forType(type).create()))
                .toList();
    }

    @GetMapping("/audit")
    @Operation(summary = "Audit log", description = "One observer's record of checkout, return, hold, fine, and payment events.")
    public List<CirculationEvent> audit() {
        return catalog.audit();
    }

    @GetMapping("/notices")
    @Operation(summary = "Patron notices", description = "The second observer. The same events as the audit log, written as email notices.")
    public List<PatronNoticeObserver.Notice> notices() {
        return catalog.notices();
    }

    @GetMapping(value = "/reports/overdue", produces = "text/plain")
    @Operation(summary = "Overdue report", description = "Plain text. Open loans whose due date is before the desk clock.")
    public String overdue() {
        return catalog.overdueReport();
    }

    @GetMapping(value = "/reports/activity", produces = "text/plain")
    @Operation(summary = "Activity report", description = "Plain text list of the audit events.")
    public String activity() {
        return catalog.activityReport();
    }
}
