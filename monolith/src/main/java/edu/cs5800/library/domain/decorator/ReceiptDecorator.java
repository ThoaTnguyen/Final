package edu.cs5800.library.domain.decorator;

public abstract class ReceiptDecorator implements Receipt {

    protected final Receipt inner;

    protected ReceiptDecorator(Receipt inner) {
        this.inner = inner;
    }
}
