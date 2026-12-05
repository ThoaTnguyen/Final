package edu.cs5800.courier.dispatch.domain.command;

public interface DispatchCommand<T> {
    String name();

    T execute();
}
