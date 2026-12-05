package edu.cs5800.library.application.command;

/** Command: a circulation request is an object the processor can execute and record. */
public interface CirculationCommand<T> {
    String name();

    T execute();
}
