# CS5800 Final — Shelfwise and Nimbus Courier

Two Java 21 applications, opened and run from **IntelliJ IDEA**:

| Part | Application | Shape | Where |
| --- | --- | --- | --- |
| 1 | Shelfwise, a library circulation desk | One monolith | `monolith` |
| 2 | Nimbus Courier, weather-aware food delivery | Three services plus RabbitMQ | `distributed` |

Part 2 has nothing to do with the library. It calls the public [Open-Meteo](https://api.open-meteo.com/) forecast API, exposes its own REST API, and moves work through RabbitMQ.

Design write-ups, UML, refactoring notes, and the prompts used while building this are in `docs/`. 
## Open this folder in IntelliJ IDEA

The project SDK is already JDK 21 (`.idea/misc.xml`).

1. IntelliJ IDEA → **File → Open** → choose this folder (`final`) → **Open as Project**.
2. If IntelliJ asks, trust the project and import the Maven project from the root `pom.xml`. You should see modules `monolith`, `order-service`, `dispatch-service`, `notification-service`, and `pipeline-test`.
3. **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner** and set the JRE to JDK 21 if it is not already. The machine default `mvn` may be a newer JDK; IntelliJ should use 21.
4. Run configurations live in `.run/`:
   - **Shelfwise (Part 1)**
   - **Nimbus Order Service**
   - **Nimbus Dispatch Service**
   - **Nimbus Notification Service**

   If a configuration is red after import, open it and set the module to the matching Maven module, or right-click the `main` method and choose **Run**.

5. To run tests inside IntelliJ: right-click `monolith/src/test` (or a single test class) → **Run**.

From a terminal, with JDK 21:

```bash
chmod +x scripts/*.sh
./scripts/mvn21.sh test
```

## Part 1 — run Shelfwise

Run **Shelfwise (Part 1)**. Then open http://localhost:8080/ or the Swagger tester at http://localhost:8080/swagger-ui.html (Try it out, then Execute; Swagger only calls the existing API). Or:

```bash
./scripts/demo-part1.sh
```

The demo loader (off during tests) seeds:

| Id | Who / what |
| --- | --- |
| `patron-ada` | Ada Lovelace, faculty |
| `patron-grace` | Grace Hopper, student |
| `patron-alan` | Alan Turing, guest |
| `copy-gof-1` | Design Patterns |
| `copy-clean-1`, `copy-clean-2` | Clean Code |
| `copy-dune-1` | Dune |

Restart the run configuration before repeating the script so the in-memory catalog is fresh.

Membership rules (`GET /api/policies`):

| Member | Open loans | Days | Renewals | Checkout blocked when balance reaches | Fine |
| --- | --- | --- | --- | --- | --- |
| Student | 3 | 14 | 1 | $10.00 | $0.25 per late day |
| Faculty | 10 | 28 | 2 | $25.00 | 3 grace days, then $0.10 per day |
| Guest | 1 | 7 | 0 | $0.01 (any fine) | $2.00 the first late day, then $1.00 per extra day |

`POST /api/admin/clock/advance?days=10` moves the desk clock so a late return can be shown without waiting overnight.

## Part 2 — run Nimbus Courier

Start RabbitMQ first. Either:

```bash
docker compose up -d
```

or, without Docker:

```bash
brew install rabbitmq
brew services start rabbitmq
```

Management UI: http://localhost:15672 (`guest` / `guest`).

Then run these three IntelliJ configurations, in any order. Each one declares the exchange and its own queues when it connects:

| Service | Port | Owns |
| --- | --- | --- |
| Nimbus Order Service | 8081 | orders, `POST /api/orders` |
| Nimbus Dispatch Service | 8082 | courier roster and assignments; calls Open-Meteo |
| Nimbus Notification Service | 8083 | notification log |

```bash
./scripts/demo-part2.sh
```

A valid order uses a partner restaurant (`Pho Bac`, `Pike Place Chowder`, or `Tamarind Tree`), 1–6 items, and a dropoff inside Seattle (latitude 47.4–47.8, longitude -122.5 to -122.2). `priority` is `WEATHER` (default) or `SPEED`.

Message contract, topic exchange `courier.topic`:

| Routing key | Producers | Consumers |
| --- | --- | --- |
| `order.placed` | order-service | dispatch-service, notification-service |
| `dispatch.assigned` | dispatch-service | notification-service, order-service |

`SPEED` does not call the weather API. `WEATHER` calls Open-Meteo. Rain, snow, storms, or wind at or above 40 km/h selects a car; otherwise a bike. If Open-Meteo fails, dispatch still assigns a car and labels the strategy `WEATHER_FALLBACK`.

## Tests

Unit tests cover each pattern. Classes named `*AcceptanceTest` drive use cases through HTTP. `NimbusPipelineAcceptanceTest` runs the order → dispatch → notification flow in one process with the same message fields the broker carries. The running services use RabbitMQ; the test profile swaps in an in-memory publisher so `mvn test` does not need a broker.

## Build a jar

```bash
./scripts/mvn21.sh -pl monolith -am package
java -jar monolith/target/monolith-1.0.0.jar
```

The three services attach an executable jar with the `exec` classifier (`order-service-1.0.0-exec.jar` and the same for dispatch and notification) so other modules can still depend on the plain jar.
