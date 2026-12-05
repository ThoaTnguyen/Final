package edu.cs5800.library.domain;

import java.time.LocalDate;

public final class Loan {

    private final String id;
    private final String copyId;
    private final String bookId;
    private final String patronId;
    private final LocalDate checkedOutOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;
    private int fineCents;
    private int renewalCount;

    public Loan(String id, String copyId, String bookId, String patronId, LocalDate checkedOutOn, LocalDate dueOn) {
        this.id = id;
        this.copyId = copyId;
        this.bookId = bookId;
        this.patronId = patronId;
        this.checkedOutOn = checkedOutOn;
        this.dueOn = dueOn;
    }

    public String id() {
        return id;
    }

    public String copyId() {
        return copyId;
    }

    public String bookId() {
        return bookId;
    }

    public String patronId() {
        return patronId;
    }

    public LocalDate checkedOutOn() {
        return checkedOutOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    public LocalDate returnedOn() {
        return returnedOn;
    }

    public int fineCents() {
        return fineCents;
    }

    public int renewalCount() {
        return renewalCount;
    }

    public boolean isOpen() {
        return returnedOn == null;
    }

    public void extend(int days) {
        this.dueOn = this.dueOn.plusDays(days);
        this.renewalCount++;
    }

    public void close(LocalDate on, int fineCents) {
        this.returnedOn = on;
        this.fineCents = fineCents;
    }
}
