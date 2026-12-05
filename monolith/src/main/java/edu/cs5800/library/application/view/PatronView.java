package edu.cs5800.library.application.view;

import edu.cs5800.library.domain.Patron;

public record PatronView(String id, String name, String email, String membership, boolean active, int balanceCents) {
    public static PatronView of(Patron patron) {
        return new PatronView(
                patron.id(),
                patron.name(),
                patron.email(),
                patron.membership().name(),
                patron.active(),
                patron.balanceCents());
    }
}
