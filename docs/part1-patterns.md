# Part 1 — design patterns

Twelve patterns are in the running code. 

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Facade | `application/CirculationFacade.java` | The controller needs one checkout call. Validation, state, receipts, and notices stay behind it. Loan and hold lists are read here too. |
| Command | `application/command/CheckoutCommand.java` and `CommandProcessor.java` | Each desk action is an object with a name. The processor records success and failure. `GET /api/admin/commands` shows that history. |
| Chain of Responsibility | `domain/chain/CheckoutHandler.java` | Active account, copy eligibility, loan limit, and fine block are separate links. A new rule is a new class plus one `link` call in `LibraryConfig`. `CheckoutChainTest` calls that same method. |
| Strategy | `domain/strategy/FineStrategy.java` | Student, faculty, and guest fines are different algorithms. Return code calls `assessCents` and does not switch on membership. `GuestPenaltyFine` takes its first-day and extra-day rates in the constructor. `GuestPolicyFactory` passes 200 and 100 cents. |
| Factory Method | `domain/factory/MembershipPolicyFactory.java` | `create()` is implemented by `StudentPolicyFactory`, `FacultyPolicyFactory`, and `GuestPolicyFactory`. Each product carries the matching strategy. `GET /api/policies` shows the products. |
| State | `domain/CopyState.java`, `AvailableState`, `CheckedOutState`, `OnHoldState` | Legal shelf moves depend on the current state. Illegal moves throw. The copy does not use a string of status checks. |
| Observer | `domain/observer/CirculationEventBus.java` | One checkout event updates the audit log and the patron notice list. The command does not mention either listener. |
| Decorator | `domain/decorator/ReceiptDecorator.java` | A plain receipt gains a fine line or a hold line by wrapping, not by editing the base receipt. |
| Builder | `domain/Book.java` (`BookBuilder`) | A book is assembled field by field. `build()` rejects a blank title, ISBN, or author. |
| Template Method | `domain/report/TextReport.java` | `render()` always prints header, rows, then footer. `OverdueReport` and `ActivityReport` only supply the header and the rows. |
| Singleton | `domain/IdGenerator.java` | One enum instance issues ids for the process. |
| Repository | `infrastructure/PatronRepository.java` and the other repository interfaces | The facade depends on interfaces. `InMemory*Repository` is the current storage. |

`LibraryConfig.checkoutChain` is the place that shows the chain order. `LibraryConfig.circulationEventBus` is the place that shows both observers.
