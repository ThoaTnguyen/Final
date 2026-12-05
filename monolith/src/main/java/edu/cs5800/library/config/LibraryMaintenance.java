package edu.cs5800.library.config;

import edu.cs5800.library.application.command.CommandProcessor;
import edu.cs5800.library.domain.observer.AuditLogObserver;
import edu.cs5800.library.domain.observer.PatronNoticeObserver;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.HoldRepository;
import edu.cs5800.library.infrastructure.LoanRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.springframework.stereotype.Service;

/** Clears in-memory state. Acceptance tests call this so cases do not leak into each other. */
@Service
public class LibraryMaintenance {

    private final PatronRepository patrons;
    private final BookRepository books;
    private final CopyRepository copies;
    private final LoanRepository loans;
    private final HoldRepository holds;
    private final AdjustableClock clock;
    private final AuditLogObserver audit;
    private final PatronNoticeObserver notices;
    private final CommandProcessor processor;

    public LibraryMaintenance(
            PatronRepository patrons,
            BookRepository books,
            CopyRepository copies,
            LoanRepository loans,
            HoldRepository holds,
            AdjustableClock clock,
            AuditLogObserver audit,
            PatronNoticeObserver notices,
            CommandProcessor processor
    ) {
        this.patrons = patrons;
        this.books = books;
        this.copies = copies;
        this.loans = loans;
        this.holds = holds;
        this.clock = clock;
        this.audit = audit;
        this.notices = notices;
        this.processor = processor;
    }

    public void reset() {
        patrons.clear();
        books.clear();
        copies.clear();
        loans.clear();
        holds.clear();
        audit.clear();
        notices.clear();
        processor.clear();
        clock.reset();
    }
}
