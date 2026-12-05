package edu.cs5800.library.domain.observer;

import edu.cs5800.library.domain.CirculationEvent;

import java.util.ArrayList;
import java.util.List;

public final class AuditLogObserver implements CirculationObserver {

    private final List<CirculationEvent> events = new ArrayList<>();

    @Override
    public synchronized void onEvent(CirculationEvent event) {
        events.add(event);
    }

    public synchronized List<CirculationEvent> all() {
        return List.copyOf(events);
    }

    public synchronized void clear() {
        events.clear();
    }
}
