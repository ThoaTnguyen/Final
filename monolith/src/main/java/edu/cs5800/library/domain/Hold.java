package edu.cs5800.library.domain;

import java.time.LocalDate;

public final class Hold {

    private final String id;
    private final String bookId;
    private final String patronId;
    private final LocalDate placedOn;
    private HoldStatus status;

    public Hold(String id, String bookId, String patronId, LocalDate placedOn) {
        this.id = id;
        this.bookId = bookId;
        this.patronId = patronId;
        this.placedOn = placedOn;
        this.status = HoldStatus.WAITING;
    }

    public String id() {
        return id;
    }

    public String bookId() {
        return bookId;
    }

    public String patronId() {
        return patronId;
    }

    public LocalDate placedOn() {
        return placedOn;
    }

    public HoldStatus status() {
        return status;
    }

    public void markReady() {
        this.status = HoldStatus.READY;
    }

    public void fulfill() {
        this.status = HoldStatus.FULFILLED;
    }
}
