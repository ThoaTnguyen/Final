package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    void save(Book book);

    Optional<Book> findById(String id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();

    void clear();
}
