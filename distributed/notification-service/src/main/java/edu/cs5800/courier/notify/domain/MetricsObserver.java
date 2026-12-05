package edu.cs5800.courier.notify.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class MetricsObserver implements NotificationObserver {

    private final ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();

    @Override
    public void onNotification(Notification notification) {
        counts.computeIfAbsent(notification.type(), key -> new LongAdder()).increment();
    }

    public Map<String, Long> snapshot() {
        Map<String, Long> view = new LinkedHashMap<>();
        counts.forEach((type, count) -> view.put(type, count.sum()));
        return view;
    }
}
