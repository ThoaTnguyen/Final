# Part 2 — Nimbus Courier context and requirements

## Context

Nimbus Courier delivers restaurant orders inside Seattle. Placing an order, choosing a courier from the weather, and telling the customer are three different jobs with three different data sets. They are three processes. They do not share a database. They talk with RabbitMQ messages and, for the customer, with a REST API.

This domain is not the library. There are no patrons, copies, or fines.

## Requirements

1. `order-service` exposes `POST /api/orders` and `GET /api/orders`. It is the REST API this project creates.
2. An order names a partner restaurant, a dropoff in the Seattle box, and 1 to 6 items. Anything else is rejected and is not published.
3. A placed order is published on RabbitMQ. Dispatch and notification both receive it.
4. `dispatch-service` calls the public Open-Meteo forecast API (no API key) for the dropoff coordinates.
5. Weather-aware selection uses a bike in clear conditions and a car in rain, snow, storms, or high wind. A speed priority skips the weather call and picks the least-loaded courier.
6. If Open-Meteo fails, the order is still assigned, to a car, with strategy `WEATHER_FALLBACK`.
7. The assignment is published on RabbitMQ. Notification records it. Order-service marks the order `ASSIGNED` and stores the courier id. Each service writes only its own data.
8. Repeated delivery of the same order does not assign a second courier. A repeated notice for the same order id and event type is stored once.
9. Weather lookups for the same rounded coordinate are cached. `GET /api/weather/stats` shows hits, misses, and log calls.
10. Unit tests, HTTP acceptance tests, and a pipeline acceptance test are included. Dispatch and notification acceptance tests each send one message and check the result. The pipeline test passes the shared `OrderPlacedMessage`. The running system uses RabbitMQ.

## Service boundaries

| Service | Data it owns | Does not own |
| --- | --- | --- |
| order-service | orders and their status | couriers, weather, notification text |
| dispatch-service | roster and assignments | the order record, the notification log |
| notification-service | notification log, metrics, transcript | orders and couriers |

## Why this split

Order intake must stay up when the weather API is slow. Dispatch can retry or fall back without the order API embedding HTTP. Notification can add a channel later by adding an observer, without either of the other services printing messages.
