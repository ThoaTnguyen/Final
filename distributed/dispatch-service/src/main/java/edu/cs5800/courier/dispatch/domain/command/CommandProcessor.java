package edu.cs5800.courier.dispatch.domain.command;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CommandProcessor {

    private final List<String> history = new ArrayList<>();

    public synchronized <T> T run(DispatchCommand<T> command) {
        try {
            T result = command.execute();
            history.add(command.name());
            return result;
        } catch (RuntimeException ex) {
            history.add(command.name() + " FAILED: " + ex.getMessage());
            throw ex;
        }
    }

    public synchronized List<String> history() {
        return List.copyOf(history);
    }
}
