# Part 2 — use cases

Actor: **Customer** through the order API. **Dispatch** and **Notification** are internal actors woken by messages.

## UC-1 Place an order

The customer posts a name, restaurant, dropoff, item count, and optional priority (`WEATHER` or `SPEED`). The order service checks the partner list, the item cap, and the Seattle box, stores the order as `PLACED`, and publishes `order.placed`. The partner names and the Seattle box come from `nimbus.orders`. The defaults are Pho Bac, Pike Place Chowder, Tamarind Tree, latitude 47.4 to 47.8, and longitude -122.5 to -122.2.

## UC-2 Reject an order we cannot deliver

An unknown restaurant, more than six items, or a dropoff outside Seattle returns HTTP 422 and publishes nothing.

## UC-3 Assign a courier

Dispatch reads `order.placed`. For `WEATHER` it asks Open-Meteo, then selects a courier, stores an assignment, and publishes `dispatch.assigned`. For `SPEED` it selects the least-loaded on-shift courier and does not call the weather API. If the assign throws, `CommandProcessor` records the command name, `FAILED:`, and the message, then throws that same exception.

## UC-4 Tell the customer

Notification reads both routing keys and stores a notice. Metrics and a plain-text transcript update from the same post. A second notice with the same order id and event type is ignored.

## UC-5 Show the assignment on the order

Order-service reads `dispatch.assigned` and sets the order to `ASSIGNED` with the courier id and name. `GET /api/orders/{id}` shows that. The order service does not learn how the courier was chosen except for the fields in the message.

## Main success path

Grace orders two items from Pho Bac at 47.6097, -122.3331 with priority `WEATHER`. Order-service returns 201. Dispatch calls Open-Meteo. In the rain it assigns Cy's car. Notification has two rows. The order GET shows `ASSIGNED` and `car-cy`.
