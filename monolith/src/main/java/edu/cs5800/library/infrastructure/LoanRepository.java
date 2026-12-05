package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    void save(Loan loan);

    Optional<Loan> findById(String id);

    Optional<Loan> findOpenByCopy(String copyId);

    List<Loan> findOpenByPatron(String patronId);

    List<Loan> findAll();

    void clear();
}
