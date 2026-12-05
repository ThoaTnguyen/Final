package edu.cs5800.library.application;

import edu.cs5800.library.application.view.BookView;
import edu.cs5800.library.application.view.CopyView;
import edu.cs5800.library.application.view.PatronView;
import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.IdGenerator;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {

    private final PatronRepository patrons;
    private final BookRepository books;
    private final CopyRepository copies;

    public CatalogService(PatronRepository patrons, BookRepository books, CopyRepository copies) {
        this.patrons = patrons;
        this.books = books;
        this.copies = copies;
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

    private BookView toView(Book book) {
        List<CopyView> copyViews = copies.findByBook(book.id()).stream().map(CopyView::of).toList();
        return new BookView(book.id(), book.isbn(), book.title(), book.author(), copyViews);
    }

    private Patron requirePatron(String id) {
        return patrons.findById(id).orElseThrow(() -> new CirculationException(404, "Patron not found"));
    }
}
