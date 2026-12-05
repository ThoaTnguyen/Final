package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Copy;

import java.util.List;
import java.util.Optional;

public interface CopyRepository {
    void save(Copy copy);

    Optional<Copy> findById(String id);

    List<Copy> findByBook(String bookId);

    List<Copy> findAll();

    void clear();
}
