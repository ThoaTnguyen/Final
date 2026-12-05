package edu.cs5800.library.domain.observer;

import edu.cs5800.library.domain.CirculationEvent;

import java.util.List;

public final class CirculationEventBus {

    private final List<CirculationObserver> observers;

    public CirculationEventBus(List<CirculationObserver> observers) {
        this.observers = List.copyOf(observers);
    }

    public void publish(CirculationEvent event) {
        for (CirculationObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
