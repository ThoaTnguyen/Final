package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Hold;

import java.util.List;
import java.util.Optional;

public interface HoldRepository {
    void save(Hold hold);

    List<Hold> findAll();

    Optional<Hold> findActive(String patronId, String bookId);

    Optional<Hold> findReady(String bookId, String patronId);

    Optional<Hold> nextWaiting(String bookId);

    int countWaiting(String bookId);

    void clear();
}
