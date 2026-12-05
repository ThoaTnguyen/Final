package edu.cs5800.library.application;

import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.observer.AuditLogObserver;
import edu.cs5800.library.domain.observer.PatronNoticeObserver;
import edu.cs5800.library.domain.report.ActivityReport;
import edu.cs5800.library.domain.report.OverdueReport;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final LoanRepository loans;
    private final AdjustableClock clock;
    private final AuditLogObserver audit;
    private final PatronNoticeObserver notices;

    public ReportService(
            LoanRepository loans,
            AdjustableClock clock,
            AuditLogObserver audit,
            PatronNoticeObserver notices
    ) {
        this.loans = loans;
        this.clock = clock;
        this.audit = audit;
        this.notices = notices;
    }

    public List<CirculationEvent> audit() {
        return audit.all();
    }

    public List<PatronNoticeObserver.Notice> notices() {
        return notices.all();
    }

    public String overdueReport() {
        var rows = loans.findAll().stream()
                .filter(loan -> loan.isOpen() && loan.dueOn().isBefore(clock.today()))
                .map(loan -> loan.id() + " patron " + loan.patronId() + " copy " + loan.copyId() + " due " + loan.dueOn())
                .toList();
        return new OverdueReport(clock.today(), rows).render();
    }

    public String activityReport() {
        var rows = audit.all().stream()
                .map(event -> event.at() + " " + event.type() + " " + event.message())
                .toList();
        return new ActivityReport(rows).render();
    }
}
