package edu.cs5800.library.domain;

/**
 * A rejected circulation request. {@code status} is the HTTP status the web layer should return.
 */
public class CirculationException extends RuntimeException {

    private final int status;

    public CirculationException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
