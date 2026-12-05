package edu.cs5800.library.domain;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Singleton: one process-wide id source. The enum form is thread-safe and cannot be constructed twice.
 */
public enum IdGenerator {
    INSTANCE;

    private final AtomicLong sequence = new AtomicLong(1);

    public String next(String prefix) {
        return prefix + "-" + sequence.getAndIncrement();
    }
}
