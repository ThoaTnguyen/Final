package edu.cs5800.library.domain.observer;

import edu.cs5800.library.domain.CirculationEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Second observer: a patron notice is produced for the same event the audit log records. */
public final class PatronNoticeObserver implements CirculationObserver {

    public record Notice(String channel, String message, Instant at) {
    }

    private final List<Notice> notices = new ArrayList<>();

    @Override
    public synchronized void onEvent(CirculationEvent event) {
        notices.add(new Notice("email", event.type() + ": " + event.message(), event.at()));
    }

    public synchronized List<Notice> all() {
        return List.copyOf(notices);
    }

    public synchronized void clear() {
        notices.clear();
    }
}
