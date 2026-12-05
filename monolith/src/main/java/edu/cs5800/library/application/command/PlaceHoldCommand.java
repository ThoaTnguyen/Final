package edu.cs5800.library.application.command;

import edu.cs5800.library.application.CirculationDeps;
import edu.cs5800.library.application.view.HoldView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationEvent;
import edu.cs5800.library.domain.CirculationEventType;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.CopyStatus;
import edu.cs5800.library.domain.Hold;
import edu.cs5800.library.domain.IdGenerator;
import edu.cs5800.library.domain.Loan;
import edu.cs5800.library.domain.Patron;

public final class PlaceHoldCommand implements CirculationCommand<HoldView> {

    private final CirculationDeps deps;
    private final String patronId;
    private final String bookId;

    public PlaceHoldCommand(CirculationDeps deps, String patronId, String bookId) {
        this.deps = deps;
        this.patronId = patronId;
        this.bookId = bookId;
    }

    @Override
    public String name() {
        return "hold " + bookId + " -> " + patronId;
    }

    @Override
    public HoldView execute() {
        Patron patron = deps.patrons().findById(patronId)
                .orElseThrow(() -> new CirculationException(404, "Patron not found"));
        if (!patron.active()) {
            throw new CirculationException(409, "Patron account is inactive");
        }
        Book book = deps.books().findById(bookId)
                .orElseThrow(() -> new CirculationException(404, "Book not found"));
        if (deps.copies().findByBook(bookId).isEmpty()) {
            throw new CirculationException(409, "Title has no copies");
        }
        boolean available = deps.copies().findByBook(bookId).stream()
                .anyMatch(copy -> copy.status() == CopyStatus.AVAILABLE);
        if (available) {
            throw new CirculationException(409, "A copy is available; check it out instead of placing a hold");
        }
        boolean alreadyBorrowed = deps.loans().findOpenByPatron(patron.id()).stream()
                .map(Loan::bookId)
                .anyMatch(bookId::equals);
        if (alreadyBorrowed) {
            throw new CirculationException(409, "Patron already has this title checked out");
        }
        if (deps.holds().findActive(patron.id(), book.id()).isPresent()) {
            throw new CirculationException(409, "Patron already has a hold on this title");
        }
        Hold hold = new Hold(IdGenerator.INSTANCE.next("hold"), book.id(), patron.id(), deps.clock().today());
        deps.holds().save(hold);
        deps.events().publish(new CirculationEvent(
                CirculationEventType.HOLD_PLACED,
                patron.name() + " is waiting for \"" + book.title() + "\"",
                deps.clock().instant()));
        return HoldView.of(hold);
    }
}
