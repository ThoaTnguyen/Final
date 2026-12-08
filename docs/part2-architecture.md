# Part 2 — architecture

Three Spring Boot processes and one RabbitMQ broker. No shared database. The wire types live in `distributed/messaging-contracts`: `OrderPlacedMessage`, `DispatchAssignedMessage`, and `AbstractJsonListener`. Order, dispatch, and notification each depend on that jar and still keep their own domain classes. The JSON fields are the contract on the broker.

```
Customer
   │  POST /api/orders
   ▼
order-service  ---- order.placed ----▶  dispatch-service
   ▲                                        │
   │                                        │  GET Open-Meteo /v1/forecast
   │                                        ▼
   └---- dispatch.assigned ----     weather, then courier strategy
                │
                └----▶ notification-service
```

Exchange: `courier.topic` (topic).

| Queue | Bound to | Declared by |
| --- | --- | --- |
| `dispatch.order.placed` | `order.placed` | dispatch-service |
| `notify.order.placed` | `order.placed` | notification-service |
| `notify.dispatch.assigned` | `dispatch.assigned` | notification-service |
| `order.dispatch.assigned` | `dispatch.assigned` | order-service |

Each service also declares the exchange, so startup order does not matter. `missing-queues-fatal` is false so a service can boot, then connect when RabbitMQ is up.

## Data responsibilities

No service reads another service's stored data. The only thing they share is the message on the broker.

| Service | Data it owns | Data it does not touch |
| --- | --- | --- |
| order-service | Orders and their status, in `OrderRepository` | Assignments, the courier roster, notices, and metrics |
| dispatch-service | Assignments in `AssignmentRepository`, and the courier roster in `CourierRoster` | The order record, notices, and metrics |
| notification-service | Notices on `NotificationBoard`, plus the metrics and transcript updated by its observers | Orders, assignments, and the courier roster |

## Why a topic exchange

Two consumers need `order.placed` (dispatch and notification). A topic (or fanout) lets both bind without the order service knowing their queue names. The order service only knows the routing key.

## Weather call chain

`DispatchConfig.weatherPort` builds the object the facade actually calls:

`LoggingWeatherDecorator` → `CachingWeatherProxy` → `OpenMeteoWeatherAdapter` → `https://api.open-meteo.com/v1/forecast`

The adapter is the only class that reads Open-Meteo's JSON. The base URL, connect timeout, and read timeout come from `nimbus.weather` in the dispatch `application.yml`. The defaults are `https://api.open-meteo.com`, 3 seconds to connect, and 5 seconds to read. The proxy skips a repeat call for the same coordinate rounded to two decimals, for `nimbus.weather.cache-seconds` (300). The decorator counts and logs every lookup, including cache hits.

## Order rules

The running order service builds the validation chain from `nimbus.orders`. `OrderRulesProperties` holds the Seattle box (latitude 47.4 to 47.8, longitude -122.5 to -122.2) and the partners Pho Bac, Pike Place Chowder, and Tamarind Tree. `OrderValidation.chain()` with no arguments uses those same values, so the unit tests and the pipeline test keep the same rules without Spring.

## Message path

1. `OrderFacade` saves the order, then `RabbitOrderPublisher` sends JSON text on `order.placed`.
2. `OrderPlacedListener` (a template-method listener) deserializes and calls `DispatchFacade.handle`.
3. The facade checks for an existing assignment, picks a strategy, and runs `AssignCourierCommand`.
4. The command updates the roster load, saves the assignment, and `RabbitAssignmentPublisher` sends `dispatch.assigned`.
5. `DispatchAssignedNoticeListener` posts to `NotificationBoard`. A second post with the same order id and event type is ignored.
6. `DispatchAssignedListener` in the order service sets the order to `ASSIGNED`.

Tests replace steps 1 and 4 with in-memory publishers (`@Profile("test")`). The production profile is the RabbitMQ adapter.
