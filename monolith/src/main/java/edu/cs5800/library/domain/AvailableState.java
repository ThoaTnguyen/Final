package edu.cs5800.library.domain;

public final class AvailableState implements CopyState {

    public static final AvailableState INSTANCE = new AvailableState();

    private AvailableState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.AVAILABLE;
    }

    @Override
    public void checkout(Copy copy, String patronId) {
        copy.setBorrowerId(patronId);
        copy.setHoldPatronId(null);
        copy.changeState(CheckedOutState.INSTANCE);
    }

    @Override
    public void returnCopy(Copy copy) {
        throw new CirculationException(409, "Copy " + copy.id() + " is already on the shelf");
    }

    @Override
    public void reserveFor(Copy copy, String patronId) {
        copy.setBorrowerId(null);
        copy.setHoldPatronId(patronId);
        copy.changeState(OnHoldState.INSTANCE);
    }
}
