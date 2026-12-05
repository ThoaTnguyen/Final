package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Patron;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPatronRepository implements PatronRepository {

    private final ConcurrentHashMap<String, Patron> store = new ConcurrentHashMap<>();

    @Override
    public void save(Patron patron) {
        store.put(patron.id(), patron);
    }

    @Override
    public Optional<Patron> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Patron> findByEmail(String email) {
        return store.values().stream().filter(patron -> patron.email().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public List<Patron> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Patron::id)).toList();
    }

    @Override
    public void clear() {
        store.clear();
    }
}
