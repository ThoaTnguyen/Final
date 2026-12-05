package edu.cs5800.library.domain;

public final class OnHoldState implements CopyState {

    public static final OnHoldState INSTANCE = new OnHoldState();

    private OnHoldState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.ON_HOLD;
    }

    @Override
    public void checkout(Copy copy, String patronId) {
        if (!patronId.equals(copy.holdPatronId())) {
            throw new CirculationException(409, "Copy " + copy.id() + " is on hold for another patron");
        }
        copy.setBorrowerId(patronId);
        copy.setHoldPatronId(null);
        copy.changeState(CheckedOutState.INSTANCE);
    }

    @Override
    public void returnCopy(Copy copy) {
        throw new CirculationException(409, "Copy " + copy.id() + " is on hold, not checked out");
    }

    @Override
    public void reserveFor(Copy copy, String patronId) {
        throw new CirculationException(409, "Copy " + copy.id() + " is already on hold");
    }
}
