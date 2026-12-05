package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Hold;
import edu.cs5800.library.domain.HoldStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryHoldRepository implements HoldRepository {

    private final CopyOnWriteArrayList<Hold> holds = new CopyOnWriteArrayList<>();

    @Override
    public void save(Hold hold) {
        holds.add(hold);
    }

    @Override
    public List<Hold> findAll() {
        return List.copyOf(holds);
    }

    @Override
    public Optional<Hold> findActive(String patronId, String bookId) {
        return holds.stream()
                .filter(hold -> hold.patronId().equals(patronId) && hold.bookId().equals(bookId))
                .filter(hold -> hold.status() != HoldStatus.FULFILLED)
                .findFirst();
    }

    @Override
    public Optional<Hold> findReady(String bookId, String patronId) {
        return holds.stream()
                .filter(hold -> hold.bookId().equals(bookId) && hold.patronId().equals(patronId))
                .filter(hold -> hold.status() == HoldStatus.READY)
                .findFirst();
    }

    @Override
    public Optional<Hold> nextWaiting(String bookId) {
        return holds.stream()
                .filter(hold -> hold.bookId().equals(bookId) && hold.status() == HoldStatus.WAITING)
                .findFirst();
    }

    @Override
    public int countWaiting(String bookId) {
        return (int) holds.stream()
                .filter(hold -> hold.bookId().equals(bookId) && hold.status() == HoldStatus.WAITING)
                .count();
    }

    @Override
    public void clear() {
        holds.clear();
    }
}
