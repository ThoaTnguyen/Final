package edu.cs5800.library.config;

import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DemoDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final PatronRepository patrons;
    private final BookRepository books;
    private final CopyRepository copies;

    public DemoDataLoader(PatronRepository patrons, BookRepository books, CopyRepository copies) {
        this.patrons = patrons;
        this.books = books;
        this.copies = copies;
    }

    @Override
    public void run(String... args) {
        patrons.save(new Patron("patron-ada", "Ada Lovelace", "ada@shelfwise.test", MembershipType.FACULTY));
        patrons.save(new Patron("patron-grace", "Grace Hopper", "grace@shelfwise.test", MembershipType.STUDENT));
        patrons.save(new Patron("patron-alan", "Alan Turing", "alan@shelfwise.test", MembershipType.GUEST));

        books.save(Book.builder().id("book-gof").isbn("0201633612").title("Design Patterns").author("Gamma et al.").build());
        books.save(Book.builder().id("book-clean").isbn("0132350882").title("Clean Code").author("Robert C. Martin").build());
        books.save(Book.builder().id("book-dune").isbn("0441172717").title("Dune").author("Frank Herbert").build());

        copies.save(new Copy("copy-gof-1", "book-gof"));
        copies.save(new Copy("copy-clean-1", "book-clean"));
        copies.save(new Copy("copy-clean-2", "book-clean"));
        copies.save(new Copy("copy-dune-1", "book-dune"));
        log.info("Shelfwise demo catalog loaded");
    }
}
