# Part 2 — refactoring

## Before

The first cut was one `OrderDispatchApp` class:

- the HTTP handler validated with a block of `if` statements
- it called Open-Meteo with `HttpURLConnection` in the same method
- it picked a bike or a car with nested conditionals over a hard-coded list
- it printed the customer message with `System.out.println`
- the order, the assignment, and the notice lived in three maps in that one class

That works for a demo and collapses as soon as the weather call is slow or a second notification channel appears. The order endpoint cannot answer while the forecast is in flight, and every new rule edits the same method.

## After

| Before | After | What improved |
| --- | --- | --- |
| One process and three maps | order, dispatch, and notification processes | Each one can restart and be read on its own port. Data ownership is obvious. |
| `if` validation in the handler | `OrderHandler` chain | Partner, item cap, and service area are separate and unit tested. |
| `HttpURLConnection` in the handler | `WeatherPort` plus `OpenMeteoWeatherAdapter` | Tests pass a fake port or a `MockRestServiceServer`. The public API shape is isolated. |
| Every lookup hits the network | `CachingWeatherProxy` in front of the adapter | Same coordinates reuse a snapshot. Stats show hits and misses. |
| `System.out` inside the lookup | `LoggingWeatherDecorator` | Logging is a wrapper. The adapter does not know about it. |
| Nested bike/car `if` | `CourierSelectionStrategy` | Weather and speed are two classes. Fallback uses the weather strategy with an "unavailable" snapshot, which is treated as severe and prefers a car. |
| Direct map writes | `OrderFacade`, `DispatchFacade`, `AssignCourierCommand` | The listener is a few lines. The command is what changes the roster and publishes. |
| One print statement | `NotificationBoard` and observers | The log, the metrics, and the transcript update together. |
| In-process calls only | RabbitMQ topic `courier.topic`, with publisher ports | Production uses `Rabbit*Publisher`. Tests use the in-memory publisher. The facade does not mention AMQP. |

## How a message moves now

`POST /api/orders` → `OrderController` → `OrderFacade` (builder, chain, repository, publisher port) → RabbitMQ `order.placed` → `OrderPlacedListener.receive` → `DispatchFacade` → weather port (decorator → proxy → adapter) → `AssignCourierCommand` → RabbitMQ `dispatch.assigned` → notification board and the order status update.

`NimbusPipelineAcceptanceTest` runs that path in one JVM. The order facade and the dispatch facade share `OrderPlacedMessage` from `messaging-contracts`, so the test passes that object through. On the real run, Jackson carries the same fields as JSON. Each service still keeps its own domain classes.

## Later changes

`OrderPlacedMessage`, `DispatchAssignedMessage`, and `AbstractJsonListener` used to be copied in all three services. They now live once in `messaging-contracts`. `OrderFacade.place` builds the placed message from the order fields.

The Open-Meteo base URL, connect timeout, and read timeout are `nimbus.weather` settings. The Seattle box and the partner names are `nimbus.orders` settings. The numbers and names are the same as before.

`DispatchAcceptanceTest` sends one order through `DispatchFacade` with a fake weather snapshot and checks the assignment at `/api/assignments`. `NotificationAcceptanceTest` posts one notice and checks `/api/notifications`.

`CommandProcessor.run` writes a history line when the command throws, then throws that same exception. `NotificationBoard.post` keeps the first notice for an order id and event type and skips a repeat.
