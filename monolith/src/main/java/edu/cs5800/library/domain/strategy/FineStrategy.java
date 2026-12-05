package edu.cs5800.library.domain.strategy;

/**
 * Strategy: overdue money is calculated by a swappable algorithm, not a switch in the return flow.
 */
public interface FineStrategy {

    String name();

    int assessCents(int daysLate);
}
