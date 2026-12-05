package edu.cs5800.courier.dispatch.domain.command;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CommandProcessor {

    private final List<String> history = new ArrayList<>();

    public synchronized <T> T run(DispatchCommand<T> command) {
        T result = command.execute();
        history.add(command.name());
        return result;
    }

    public synchronized List<String> history() {
        return List.copyOf(history);
    }
}
