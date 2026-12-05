package edu.cs5800.library.domain;

public final class CheckedOutState implements CopyState {

    public static final CheckedOutState INSTANCE = new CheckedOutState();

    private CheckedOutState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.CHECKED_OUT;
    }

    @Override
    public void checkout(Copy copy, String patronId) {
        throw new CirculationException(409, "Copy " + copy.id() + " is already checked out");
    }

    @Override
    public void returnCopy(Copy copy) {
        copy.setBorrowerId(null);
        copy.changeState(AvailableState.INSTANCE);
    }

    @Override
    public void reserveFor(Copy copy, String patronId) {
        throw new CirculationException(409, "Copy " + copy.id() + " is still checked out");
    }
}
