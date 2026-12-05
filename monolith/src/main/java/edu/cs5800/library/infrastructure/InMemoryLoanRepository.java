package edu.cs5800.library.infrastructure;

import edu.cs5800.library.domain.Loan;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryLoanRepository implements LoanRepository {

    private final ConcurrentHashMap<String, Loan> store = new ConcurrentHashMap<>();

    @Override
    public void save(Loan loan) {
        store.put(loan.id(), loan);
    }

    @Override
    public Optional<Loan> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Loan> findOpenByCopy(String copyId) {
        return store.values().stream().filter(loan -> loan.copyId().equals(copyId) && loan.isOpen()).findFirst();
    }

    @Override
    public List<Loan> findOpenByPatron(String patronId) {
        return store.values().stream()
                .filter(loan -> loan.patronId().equals(patronId) && loan.isOpen())
                .sorted(Comparator.comparing(Loan::id))
                .toList();
    }

    @Override
    public List<Loan> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Loan::id)).toList();
    }

    @Override
    public void clear() {
        store.clear();
    }
}
