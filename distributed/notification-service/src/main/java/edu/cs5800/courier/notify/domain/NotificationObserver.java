package edu.cs5800.courier.notify.domain;

public interface NotificationObserver {
    void onNotification(Notification notification);
}
