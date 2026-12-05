package edu.cs5800.courier.notify.domain;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class TranscriptObserver implements NotificationObserver {

    private final List<String> lines = new CopyOnWriteArrayList<>();

    @Override
    public void onNotification(Notification notification) {
        lines.add(notification.at() + " [" + notification.type() + "] " + notification.message());
    }

    public List<String> lines() {
        return List.copyOf(lines);
    }
}
