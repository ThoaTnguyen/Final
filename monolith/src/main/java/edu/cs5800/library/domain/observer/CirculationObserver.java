package edu.cs5800.library.domain.observer;

import edu.cs5800.library.domain.CirculationEvent;

/** Observer: reacts to a circulation event without the command knowing the concrete listeners. */
public interface CirculationObserver {
    void onEvent(CirculationEvent event);
}
