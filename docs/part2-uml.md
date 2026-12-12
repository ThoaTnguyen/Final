# Part 2 — UML

## Components and the broker

```mermaid
flowchart LR
  Customer[Customer]
  Order[order-service]
  Rabbit[RabbitMQ courier.topic]
  Dispatch[dispatch-service]
  Weather[Open-Meteo]
  Note[notification-service]
  Customer -->|POST /api/orders| Order
  Order -->|order.placed| Rabbit
  Rabbit -->|order.placed| Dispatch
  Rabbit -->|order.placed| Note
  Dispatch -->|GET /v1/forecast| Weather
  Dispatch -->|dispatch.assigned| Rabbit
  Rabbit -->|dispatch.assigned| Note
  Rabbit -->|dispatch.assigned| Order
```

The three services depend on the `messaging-contracts` library for `OrderPlacedMessage`, `DispatchAssignedMessage`, and `AbstractJsonListener`. That library is compiled into each service. It has no port of its own.

## Class diagram inside dispatch

```mermaid
classDiagram
  class DispatchFacade
  class WeatherPort
  class OpenMeteoWeatherAdapter
  class CachingWeatherProxy
  class LoggingWeatherDecorator
  class CourierSelectionStrategy
  class AssignCourierCommand
  class CourierFactory
  DispatchFacade --> WeatherPort
  DispatchFacade --> CourierSelectionStrategy
  DispatchFacade --> AssignCourierCommand
  LoggingWeatherDecorator --> CachingWeatherProxy
  CachingWeatherProxy --> OpenMeteoWeatherAdapter
  OpenMeteoWeatherAdapter ..|> WeatherPort
  CachingWeatherProxy ..|> WeatherPort
  LoggingWeatherDecorator ..|> WeatherPort
  WeatherAwareSelection ..|> CourierSelectionStrategy
  FastestAvailableSelection ..|> CourierSelectionStrategy
  BikeCourierFactory --|> CourierFactory
  CarCourierFactory --|> CourierFactory
```

## Sequence for a weather-aware order

```mermaid
sequenceDiagram
  participant Client
  participant Order as order-service
  participant MQ as RabbitMQ
  participant Dispatch as dispatch-service
  participant Meteo as Open-Meteo
  participant Notify as notification-service
  Client->>Order: POST /api/orders
  Order->>MQ: order.placed
  MQ->>Notify: order.placed
  MQ->>Dispatch: order.placed
  Dispatch->>Meteo: GET /v1/forecast
  Meteo-->>Dispatch: temperature, precip, wind, code
  Dispatch->>MQ: dispatch.assigned
  MQ->>Notify: dispatch.assigned
  MQ->>Order: dispatch.assigned
  Client->>Order: GET /api/orders/{id}
  Order-->>Client: status ASSIGNED
```
