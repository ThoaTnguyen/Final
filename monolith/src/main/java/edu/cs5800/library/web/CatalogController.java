package edu.cs5800.library.web;

import edu.cs5800.library.application.CatalogService;
import edu.cs5800.library.application.view.BookView;
import edu.cs5800.library.application.view.CopyView;
import edu.cs5800.library.web.dto.CreateBookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalog", description = "Books and shelf copies.")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/books")
    @Operation(summary = "List books", description = "Demo titles: book-gof (copy-gof-1), book-dune (copy-dune-1), book-clean (copy-clean-1 and copy-clean-2).")
    public List<BookView> books() {
        return catalog.books();
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a book", description = "ISBN must be new. The demo ISBNs 0201633612, 0441172717, and 0132350882 are already used.")
    public BookView addBook(@Valid @RequestBody CreateBookRequest request) {
        return catalog.addBook(request.isbn(), request.title(), request.author());
    }

    @PostMapping("/books/{bookId}/copies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a copy", description = "book-gof is the title that already has copy-gof-1.")
    public CopyView addCopy(@Parameter(example = "book-gof") @PathVariable String bookId) {
        return catalog.addCopy(bookId);
    }

    @GetMapping("/copies")
    @Operation(summary = "List copies", description = "Look here for AVAILABLE, CHECKED_OUT, or ON_HOLD. Demo copies: copy-gof-1, copy-dune-1, copy-clean-1.")
    public List<CopyView> copies() {
        return catalog.copies();
    }
}
