package edu.cs5800.library.application.view;

import edu.cs5800.library.domain.Hold;

import java.time.LocalDate;

public record HoldView(String id, String bookId, String patronId, LocalDate placedOn, String status) {
    public static HoldView of(Hold hold) {
        return new HoldView(hold.id(), hold.bookId(), hold.patronId(), hold.placedOn(), hold.status().name());
    }
}
