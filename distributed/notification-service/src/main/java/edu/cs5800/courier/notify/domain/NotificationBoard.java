package edu.cs5800.courier.notify.domain;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer subject. Posting a notification updates the log and tells every registered observer.
 */
public final class NotificationBoard {

    private final List<NotificationObserver> observers;
    private final List<Notification> log = new CopyOnWriteArrayList<>();

    public NotificationBoard(List<NotificationObserver> observers) {
        this.observers = List.copyOf(observers);
    }

    public void post(Notification notification) {
        for (Notification existing : log) {
            if (existing.orderId().equals(notification.orderId()) && existing.type().equals(notification.type())) {
                return;
            }
        }
        log.add(notification);
        for (NotificationObserver observer : observers) {
            observer.onNotification(notification);
        }
    }

    public List<Notification> all() {
        return List.copyOf(log);
    }
}
