# Part 1 — UML

## Use case

```mermaid
flowchart LR
  Librarian((Librarian))
  Librarian --> UC1[Register patron]
  Librarian --> UC2[Add book and copy]
  Librarian --> UC3[Check out]
  Librarian --> UC4[Return]
  Librarian --> UC5[Renew]
  Librarian --> UC6[Place hold]
  Librarian --> UC7[Pay fine]
  Librarian --> UC8[Read reports]
```

Catalog, account, and report work are separate application services: `CatalogService`, `PatronAccountService`, and `ReportService`. The diagram below shows the patterns, not every service.

## Class diagram (the patterns, not every DTO)

```mermaid
classDiagram
  class CirculationFacade
  class CommandProcessor
  class CirculationCommand
  class CheckoutHandler
  class FineStrategy
  class MembershipPolicyFactory
  class CopyState
  class CirculationObserver
  class Receipt
  class TextReport
  CirculationFacade --> CommandProcessor
  CommandProcessor --> CirculationCommand
  CirculationCommand --> CheckoutHandler
  CirculationCommand --> CopyState
  CirculationCommand --> FineStrategy
  MembershipPolicyFactory --> FineStrategy
  CirculationCommand --> CirculationObserver
  CirculationCommand --> Receipt
  TextReport <|-- OverdueReport
  TextReport <|-- ActivityReport
  CheckoutHandler <|-- PatronActiveHandler
  CheckoutHandler <|-- CopyEligibleHandler
  CheckoutHandler <|-- LoanLimitHandler
  CheckoutHandler <|-- FineBlockHandler
  CopyState <|-- AvailableState
  CopyState <|-- CheckedOutState
  CopyState <|-- OnHoldState
  FineStrategy <|-- StandardDailyFine
  FineStrategy <|-- GracePeriodFine
  FineStrategy <|-- GuestPenaltyFine
  Receipt <|-- PlainLoanReceipt
  Receipt <|-- FineNoticeDecorator
  CirculationObserver <|-- AuditLogObserver
  CirculationObserver <|-- PatronNoticeObserver
```

## Checkout sequence

```mermaid
sequenceDiagram
  participant Client
  participant Controller
  participant Facade
  participant Processor
  participant Command
  participant Chain
  participant Copy
  participant Bus
  Client->>Controller: POST /api/circulation/checkout
  Controller->>Facade: checkout(patronId, copyId)
  Facade->>Processor: execute(CheckoutCommand)
  Processor->>Command: execute()
  Command->>Chain: handle(context)
  Chain-->>Command: accepted
  Command->>Copy: checkout(patronId)
  Command->>Bus: CHECKED_OUT
  Bus-->>Command: audit and notice updated
  Command-->>Controller: CheckoutView
  Controller-->>Client: 200 JSON
```
