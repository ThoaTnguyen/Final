package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Copy;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCopyRepository implements CopyRepository {

    private final ConcurrentHashMap<String, Copy> store = new ConcurrentHashMap<>();

    @Override
    public void save(Copy copy) {
        store.put(copy.id(), copy);
    }

    @Override
    public Optional<Copy> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Copy> findByBook(String bookId) {
        return store.values().stream()
                .filter(copy -> copy.bookId().equals(bookId))
                .sorted(Comparator.comparing(Copy::id))
                .toList();
    }

    @Override
    public List<Copy> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Copy::id)).toList();
    }

    @Override
    public void clear() {
        store.clear();
    }
}
