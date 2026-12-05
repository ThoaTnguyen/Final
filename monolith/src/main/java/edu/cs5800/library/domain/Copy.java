package edu.cs5800.library.domain;

/**
 * Context for the State pattern. Public transitions delegate to the current {@link CopyState}.
 */
public final class Copy {

    private final String id;
    private final String bookId;
    private CopyState state;
    private String borrowerId;
    private String holdPatronId;

    public Copy(String id, String bookId) {
        if (id == null || id.isBlank() || bookId == null || bookId.isBlank()) {
            throw new CirculationException(400, "Copy id and book id are required");
        }
        this.id = id;
        this.bookId = bookId;
        this.state = AvailableState.INSTANCE;
    }

    public String id() {
        return id;
    }

    public String bookId() {
        return bookId;
    }

    public CopyStatus status() {
        return state.status();
    }

    public String borrowerId() {
        return borrowerId;
    }

    public String holdPatronId() {
        return holdPatronId;
    }

    public void checkout(String patronId) {
        state.checkout(this, patronId);
    }

    public void returnCopy() {
        state.returnCopy(this);
    }

    public void reserveFor(String patronId) {
        state.reserveFor(this, patronId);
    }

    void changeState(CopyState state) {
        this.state = state;
    }

    void setBorrowerId(String borrowerId) {
        this.borrowerId = borrowerId;
    }

    void setHoldPatronId(String holdPatronId) {
        this.holdPatronId = holdPatronId;
    }
}
