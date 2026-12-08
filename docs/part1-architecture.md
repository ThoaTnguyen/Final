# Part 1 — architecture

Shelfwise is one Spring Boot process. A request never leaves that process.

```
HTTP  →  web controllers
            │  checkout, return, renew, hold, and loan/hold lists go through CirculationFacade
            │  patrons, books, and copies go through CatalogService
            │  payments and deactivation go through PatronAccountService
            │  audit, notices, and printed reports go through ReportService
            ▼
      application commands
            │  CheckoutCommand, ReturnCommand, RenewCommand, PlaceHoldCommand
            ▼
      domain rules
            │  state, strategy, factory, chain, decorator, observer, reports
            ▼
      repository interfaces
            │
            ▼
      in-memory maps (one JVM)
```

## Request to response (checkout)

1. `CirculationController` receives `POST /api/circulation/checkout`.
2. Bean validation checks that both ids are present. Failures become HTTP 400.
3. `CirculationFacade.checkout` builds a `CheckoutCommand` and gives it to `CommandProcessor`.
4. The command loads the patron, copy, and book. Missing rows become HTTP 404.
5. `MembershipPolicyFactory` builds the policy, including the fine strategy, for that membership.
6. The checkout chain runs: active account, copy eligibility, loan limit, fine block. The first failure throws `CirculationException` and nothing is saved.
7. `Copy.checkout` asks the current `CopyState` to transition. A second checkout of the same copy fails inside the state even if the chain were skipped.
8. A ready hold is fulfilled only when this copy was the one reserved for the patron. Checking out a different copy of the same title leaves the reserved copy on hold.
9. A `Loan` is stored. A `PlainLoanReceipt` is wrapped with a `HoldNoticeDecorator` when other patrons are still waiting.
10. `CirculationEventBus` tells `AuditLogObserver` and `PatronNoticeObserver`.
11. The controller returns the loan id, due date, balance, and receipt text as JSON.

A return follows the same path with `ReturnCommand`. `execute` calls `assessFine`, `closeLoan`, `handOffToNextHold`, and `buildReceipt`, then publishes the return events. The fine, the shelf move, and the next hold are unchanged.

## Why one process

The desk rules need a consistent copy state, loan, and balance at the same moment. Putting them in one process avoids a distributed transaction for a single branch. The repository interfaces are the seam if the maps are later replaced.

## Packages

| Package | Role |
| --- | --- |
| `web` | HTTP, request DTOs, exception status codes |
| `application` | Facade, commands, catalog, account, and reports |
| `domain` | Rules and patterns |
| `infrastructure` | Clock and in-memory repositories |
| `config` | Chain wiring, event bus, demo seed, test reset |
