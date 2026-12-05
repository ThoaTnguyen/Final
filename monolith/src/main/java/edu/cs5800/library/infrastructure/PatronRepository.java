package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Patron;

import java.util.List;
import java.util.Optional;

/** Repository: the application talks to this interface, not to a map or a database. */
public interface PatronRepository {
    void save(Patron patron);

    Optional<Patron> findById(String id);

    Optional<Patron> findByEmail(String email);

    List<Patron> findAll();

    void clear();
}
