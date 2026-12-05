package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBookRepository implements BookRepository {

    private final ConcurrentHashMap<String, Book> store = new ConcurrentHashMap<>();

    @Override
    public void save(Book book) {
        store.put(book.id(), book);
    }

    @Override
    public Optional<Book> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return store.values().stream().filter(book -> book.isbn().equals(isbn)).findFirst();
    }

    @Override
    public List<Book> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Book::title)).toList();
    }

    @Override
    public void clear() {
        store.clear();
    }
}
