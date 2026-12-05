package edu.cs5800.library.domain.decorator;

public final class HoldNoticeDecorator extends ReceiptDecorator {

    private final int waitingCount;

    public HoldNoticeDecorator(Receipt inner, int waitingCount) {
        super(inner);
        this.waitingCount = waitingCount;
    }

    @Override
    public String text() {
        return inner.text() + " | waiting holds: " + waitingCount;
    }
}
