package edu.cs5800.library.application;

import edu.cs5800.library.application.view.BookView;
import edu.cs5800.library.application.view.CopyView;
import edu.cs5800.library.application.view.HoldView;
import edu.cs5800.library.application.view.LoanView;
import edu.cs5800.library.application.view.PatronView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.IdGenerator;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.observer.AuditLogObserver;
import edu.cs5800.library.domain.observer.CirculationEventBus;
import edu.cs5800.library.domain.observer.PatronNoticeObserver;
import edu.cs5800.library.domain.report.ActivityReport;
import edu.cs5800.library.domain.report.OverdueReport;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.HoldRepository;
import edu.cs5800.library.infrastructure.LoanRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {

    private final PatronRepository patrons;
    private final BookRepository books;
    private final CopyRepository copies;
    private final LoanRepository loans;
    private final HoldRepository holds;
    private final AdjustableClock clock;
    private final CirculationEventBus events;
    private final AuditLogObserver audit;
    private final PatronNoticeObserver notices;

    public CatalogService(
            PatronRepository patrons,
            BookRepository books,
            CopyRepository copies,
            LoanRepository loans,
            HoldRepository holds,
            AdjustableClock clock,
            CirculationEventBus events,
            AuditLogObserver audit,
            PatronNoticeObserver notices
    ) {
        this.patrons = patrons;
        this.books = books;
        this.copies = copies;
        this.loans = loans;
        this.holds = holds;
        this.clock = clock;
        this.events = events;
        this.audit = audit;
        this.notices = notices;
    }

    public PatronView register(String name, String email, MembershipType membership) {
        if (patrons.findByEmail(email).isPresent()) {
            throw new CirculationException(409, "Email is already registered");
        }
        Patron patron = new Patron(IdGenerator.INSTANCE.next("patron"), name, email, membership);
        patrons.save(patron);
        return PatronView.of(patron);
    }

    public BookView addBook(String isbn, String title, String author) {
        if (books.findByIsbn(isbn).isPresent()) {
            throw new CirculationException(409, "ISBN is already in the catalog");
        }
        Book book = Book.builder().isbn(isbn).title(title).author(author).build();
        books.save(book);
        return toView(book);
    }

    public CopyView addCopy(String bookId) {
        if (books.findById(bookId).isEmpty()) {
            throw new CirculationException(404, "Book not found");
        }
        Copy copy = new Copy(IdGenerator.INSTANCE.next("copy"), bookId);
        copies.save(copy);
        return CopyView.of(copy);
    }

    public PatronView pay(String patronId, int amountCents) {
        Patron patron = requirePatron(patronId);
        patron.pay(amountCents);
        events.publish(new CirculationEvent(
                CirculationEventType.PAYMENT,
                patron.name() + " paid " + amountCents + " cents",
                clock.instant()));
        return PatronView.of(patron);
    }

    public PatronView deactivate(String patronId) {
        Patron patron = requirePatron(patronId);
        if (!loans.findOpenByPatron(patronId).isEmpty()) {
            throw new CirculationException(409, "Return open loans before deactivating the account");
        }
        patron.deactivate();
        events.publish(new CirculationEvent(
                CirculationEventType.PATRON_DEACTIVATED,
                patron.name() + " was deactivated",
                clock.instant()));
        return PatronView.of(patron);
    }

    public List<PatronView> patrons() {
        return patrons.findAll().stream().map(PatronView::of).toList();
    }

    public PatronView patron(String id) {
        return PatronView.of(requirePatron(id));
    }

    public List<BookView> books() {
        return books.findAll().stream().map(this::toView).toList();
    }

    public List<CopyView> copies() {
        return copies.findAll().stream().map(CopyView::of).toList();
    }

    public List<LoanView> loans() {
        return loans.findAll().stream().map(LoanView::of).toList();
    }

    public List<HoldView> holds() {
        return holds.findAll().stream().map(HoldView::of).toList();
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

    private BookView toView(Book book) {
        List<CopyView> copyViews = copies.findByBook(book.id()).stream().map(CopyView::of).toList();
        return new BookView(book.id(), book.isbn(), book.title(), book.author(), copyViews);
    }

    private Patron requirePatron(String id) {
        return patrons.findById(id).orElseThrow(() -> new CirculationException(404, "Patron not found"));
    }
}
