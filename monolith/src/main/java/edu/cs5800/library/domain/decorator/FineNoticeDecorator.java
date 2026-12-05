package edu.cs5800.library.domain.decorator;

import java.util.Locale;

public final class FineNoticeDecorator extends ReceiptDecorator {

    private final int fineCents;

    public FineNoticeDecorator(Receipt inner, int fineCents) {
        super(inner);
        this.fineCents = fineCents;
    }

    @Override
    public String text() {
        return inner.text() + " | fine $" + String.format(Locale.US, "%.2f", fineCents / 100.0);
    }
}
