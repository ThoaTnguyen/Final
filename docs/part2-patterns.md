# Part 2 — design patterns

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Facade | `order/application/OrderFacade.java`, `dispatch/application/DispatchFacade.java` | Controllers and listeners call one method. Validation, weather, selection, and publish stay inside. |
| Adapter | `dispatch/domain/weather/OpenMeteoWeatherAdapter.java` | The domain asks a `WeatherPort` for a snapshot. The adapter hides RestClient and Open-Meteo's JSON. `RabbitOrderPublisher` and `RabbitAssignmentPublisher` are the same idea for the broker. |
| Proxy | `dispatch/domain/weather/CachingWeatherProxy.java` | Repeat lookups should not hit the public API. The facade cannot tell the proxy from the adapter. |
| Decorator | `dispatch/domain/weather/LoggingWeatherDecorator.java` | Logging and a call counter wrap the cache without editing it. `DispatchConfig` stacks decorator, proxy, adapter. |
| Strategy | `dispatch/domain/strategy/CourierSelectionStrategy.java` | Weather-aware and fastest selection are interchangeable. `SPEED` vs `WEATHER` picks the object. |
| Factory Method | `dispatch/domain/factory/CourierFactory.java` | `hire()` always marks the courier on shift. `BikeCourierFactory` and `CarCourierFactory` decide the vehicle. The roster seed uses both. |
| Chain of Responsibility | `order/domain/chain/OrderHandler.java` | Item cap, partner restaurant, and Seattle box are three links. The running app reads the box and the partner names from `nimbus.orders`. |
| Builder | `order/domain/DeliveryOrder.java` | A half-built order cannot be stored. `build()` checks name, restaurant, Earth coordinates, and a positive item count. The chain then applies business policy. |
| Template Method | `messaging-contracts` `AbstractJsonListener` | `receive()` always deserializes, then before, handle, and after. Each listener only implements `handle`. One class serves all three services. |
| Observer | `notify/domain/NotificationBoard.java` | One posted notice updates `MetricsObserver` and `TranscriptObserver`. A second notice with the same order id and type is ignored, so the counts stay at one. |
| Command | `dispatch/domain/command/AssignCourierCommand.java` and `CommandProcessor.java` | Assignment is one named command. `GET /api/commands` lists what ran. A failure is stored as the command name plus `FAILED:` and the message, then the same exception is thrown again. |
| Singleton | `order/domain/OrderIds.java` | One id sequence inside the order-service process. |
| Repository | `OrderRepository`, `AssignmentRepository` | Each service stores only its aggregate, behind an interface. |

`GET /api/weather/stats` is the demo for the decorator (`logCalls`) and the proxy (`cacheHits`, `cacheMisses`).
