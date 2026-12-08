# Part 2 — refactoring

Commit `8bb35ac` already contained three services, the Open-Meteo adapter, the weather proxy and decorator, the courier strategies, RabbitMQ publishers, and the notification observers. The changes below are the five commits after that. Each "before" snippet is from `8bb35ac`. Each "after" snippet is the current code.

## How a message moves now

`POST /api/orders` → `OrderController` → `OrderFacade` (builder, chain, repository, publisher port) → RabbitMQ `order.placed` → `OrderPlacedListener.receive` → `DispatchFacade` → weather port (decorator → proxy → adapter) → `AssignCourierCommand` → RabbitMQ `dispatch.assigned` → notification board and the order status update.

`NimbusPipelineAcceptanceTest` runs that path in one JVM. The order facade and the dispatch facade share `OrderPlacedMessage` from `messaging-contracts`, so the test passes that object through. On the real run, Jackson carries the same fields as JSON. Each service still keeps its own domain classes.

## Share message contracts and the listener base class

**Problem.** `OrderPlacedMessage`, `DispatchAssignedMessage`, and `AbstractJsonListener` were copied in the order, dispatch, and notification services.

**Before** (`8bb35ac`, order service)

```java
import edu.cs5800.courier.order.messaging.OrderPlacedMessage;

publisher.publishPlaced(OrderPlacedMessage.from(order));
```

The same listener shape lived in `dispatch.messaging.AbstractJsonListener` and `notify.messaging.AbstractJsonListener`.

**After** (current code)

```java
import edu.cs5800.courier.messaging.OrderPlacedMessage;

publisher.publishPlaced(new OrderPlacedMessage(
        order.id(),
        order.customerName(),
        order.restaurant(),
        order.dropoffLatitude(),
        order.dropoffLongitude(),
        order.itemCount(),
        order.priority().name(),
        order.placedAt()));
```

`AbstractJsonListener` now lives once in `distributed/messaging-contracts`. The three services depend on that jar.

**Why it is better.** A field change is made in one class. The pipeline test can pass the same message object into dispatch.

**Commit:** `refactor(part2): share message contracts and listener base class`

## Move weather and order rules to configuration

**Problem.** The Open-Meteo URL and timeouts, the Seattle box, and the partner names were fixed in Java.

**Before** (`8bb35ac`)

```java
factory.setConnectTimeout(Duration.ofSeconds(3));
factory.setReadTimeout(Duration.ofSeconds(5));
return RestClient.builder()
        .baseUrl("https://api.open-meteo.com")
        .requestFactory(factory)
        .build();
```

```java
boolean inside = lat >= 47.4 && lat <= 47.8 && lon >= -122.5 && lon <= -122.2;
```

```java
public static final Set<String> PARTNERS = Set.of(
        "Pho Bac", "Pike Place Chowder", "Tamarind Tree");
```

**After** (current code)

```java
@Value("${nimbus.weather.base-url:https://api.open-meteo.com}") String baseUrl,
@Value("${nimbus.weather.connect-timeout-seconds:3}") long connectTimeoutSeconds,
@Value("${nimbus.weather.read-timeout-seconds:5}") long readTimeoutSeconds
```

`ServiceAreaHandler` takes the four bounds in its constructor. `RestaurantHandler` takes the partner names. The running app reads both from `nimbus.orders` in `application.yml`. The numbers and names are the same as before.

**Why it is better.** A different box or partner list is a settings change. The domain classes stay free of those literals.

**Commit:** `refactor(part2): move weather and order rules to configuration`

## Make the dispatch and notification acceptance tests real

**Problem.** The acceptance tests only checked that a page was empty or that the stats started at zero. They never sent an order or a notice.

**Before** (`8bb35ac`)

```java
mvc.perform(get("/api/assignments"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());
```

```java
mvc.perform(get("/api/notifications"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
```

**After** (current code)

```java
Assignment assignment = facade.handle(new OrderPlacedMessage(
        "ord-accept", "Grace", "Pho Bac", 47.61, -122.33, 2, "WEATHER",
        Instant.parse("2026-12-04T18:00:00Z")));
assertThat(assignment.courierId()).isEqualTo("car-cy");
```

```java
board.post(new Notification(
        "ORDER_PLACED", "ord-1", "Grace ordered from Pho Bac",
        Instant.parse("2026-12-04T18:00:00Z")));
mvc.perform(get("/api/notifications"))
        .andExpect(jsonPath("$[0].orderId").value("ord-1"));
```

The dispatch test uses a fake rainy snapshot, so it does not call Open-Meteo.

**Why it is better.** A broken assignment or a broken notice list fails the test.

**Commit:** `test(part2): make dispatch and notification acceptance tests real`

## Record failed assignments in command history

**Problem.** `CommandProcessor.run` wrote a history line only after `execute` returned. A failed assign left no line.

**Before** (`8bb35ac`)

```java
public synchronized <T> T run(DispatchCommand<T> command) {
    T result = command.execute();
    history.add(command.name());
    return result;
}
```

**After** (current code)

```java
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
```

**Why it is better.** `GET /api/commands` shows the failed assign, and the caller still gets the original exception.

**Commit:** `fix(part2): record failed assignments in command history`

## Ignore duplicate notices

**Problem.** `NotificationBoard.post` stored a notice every time, including a second delivery of the same order and event type.

**Before** (`8bb35ac`)

```java
public void post(Notification notification) {
    log.add(notification);
    for (NotificationObserver observer : observers) {
        observer.onNotification(notification);
    }
}
```

**After** (current code)

```java
public void post(Notification notification) {
    for (Notification existing : log) {
        if (existing.orderId().equals(notification.orderId())
                && existing.type().equals(notification.type())) {
            return;
        }
    }
    log.add(notification);
    for (NotificationObserver observer : observers) {
        observer.onNotification(notification);
    }
}
```

**Why it is better.** A repeated RabbitMQ delivery does not add a second row or increment the metrics again. A different event type for the same order is still stored.

**Commit:** `fix(part2): ignore duplicate notices`

## Future work

These are still in the current code.

- A listener that fails does not retry, and there is no dead-letter queue. `default-requeue-rejected` is false, so the failed message is dropped.
- `OrderFacade.place` saves the order and then publishes. If RabbitMQ rejects the publish, the order stays `PLACED` and a retry can create a second order.
- `AssignCourierCommand` saves the assignment and increments the courier load before publish. A failed publish is not sent again, and `DispatchFacade` returns an existing assignment without publishing it.
