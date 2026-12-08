# Prompt:
Read this file CS_2026_Final-1.docx for a better understanding of the requirements.. Below is the design. Your job is to IMPLEMENT it in code. I must understand and explain every part, so keep the code simple, clean, and well named.

PART 1: MONOLITH 

App: "Shelfwise", a library circulation desk. One program on port 8080, REST API.
Context: A librarian registers patrons (student, faculty, guest), manages books and copies, checks copies out, returns them, renews loans, places holds, charges late fines, and prints reports.

Requirements:
- Three membership types with different loan limits, loan days, renewals and fine rules.
- A copy can only be checked out if the patron is active, the copy is available (or held for that patron), the loan limit is not reached, and the fine balance is low enough.
- Late returns create fines. Patrons can pay fines.
- Every action is recorded in an audit log and creates a patron notice.

Use cases: register patron, add book and copy, check out, return (with fine), renew, place hold, pay fine, view overdue report.

Design patterns :
1. Facade: CirculationFacade is the single entry point for checkout, return, renew and hold.
2. Command: each desk action is a command object run by a CommandProcessor that records success or failure.
3. Chain of Responsibility: checkout rules (active patron, copy available, loan limit, fine balance) are separate handler classes in a chain.
4. Strategy: fine calculation is a FineStrategy with different classes per membership.
5. State: a copy has states Available, CheckedOut and OnHold, and each state decides what is allowed.
6. Observer: one circulation event updates the audit log and the patron notices.
7. Decorator: receipt text gets extra lines (fine, waiting hold) by wrapping the base receipt.
You may add Factory Method (membership policies) and Repository (storage interfaces) where natural.

Layers: web (controllers), application (facade, commands, services), domain (rules, patterns), infrastructure (in-memory repositories).

PART 2: DISTRIBUTED 
App: "Nimbus Courier", a food-delivery system for Seattle. It is NOT related to Part 1.

Services (each owns its own data, no shared database):
- order-service (port 8081): accepts and stores orders. REST API that we create.
- dispatch-service (port 8082): chooses a courier. Calls the open public API Open-Meteo (no key) for Seattle weather.
- notification-service (port 8083): stores notices.
- Message broker: RabbitMQ. Topic exchange "courier.topic". Messages: order.placed and dispatch.assigned.

Flow: customer POSTs an order, order-service validates and saves it and publishes order.placed. Dispatch and notification both read it. Dispatch gets the weather, picks a bike (clear weather) or a car (bad weather), saves the assignment and publishes dispatch.assigned. Order-service marks the order ASSIGNED, and notification stores a notice.

Design patterns:
1. Adapter: OpenMeteoWeatherAdapter hides the weather API format behind a WeatherPort.
2. Proxy: CachingWeatherProxy caches weather lookups for a few minutes.
3. Strategy: courier selection (weather-aware or fastest available).
4. Chain of Responsibility: order validation rules (item count, partner restaurant, Seattle area).
5. Observer: NotificationBoard tells a metrics observer and a transcript observer.
6. Builder: DeliveryOrder is built step by step and checked before saving.
7. Factory Method: CourierFactory hires bike or car couriers.
You may add Facade, Command, Template Method and Repository where natural.

FOR BOTH PARTS 
- Write unit tests for the patterns and rules.
- Write acceptance tests that match the use cases (Part 1 over real HTTP, Part 2 through the services).
- Add a demo script for each part that shows the running system.
- Write docs in a docs/ folder: context and requirements, use cases, UML (Mermaid: use case, class, sequence; for Part 2 also a component diagram), architecture, and the pattern list with where each pattern is in the code and why it fits.
- Write README.md with setup steps.

