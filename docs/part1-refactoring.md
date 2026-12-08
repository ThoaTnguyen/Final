# Part 1 — refactoring

## Before

The first shape of the desk was one `CirculationDesk` method per action. Checkout looked like this:

```java
public String checkout(String patronId, String copyId) {
    Patron patron = patrons.get(patronId);
    Copy copy = copies.get(copyId);
    if (!patron.active) return "inactive";
    if (!copy.status.equals("AVAILABLE") && !copy.holdPatronId.equals(patronId)) return "unavailable";
    int limit = switch (patron.membership) {
        case STUDENT -> 3;
        case FACULTY -> 10;
        case GUEST -> 1;
    };
    if (openLoans(patronId) >= limit) return "too many loans";
    int block = switch (patron.membership) {
        case STUDENT -> 1000;
        case FACULTY -> 2500;
        case GUEST -> 1;
    };
    if (patron.balanceCents >= block) return "balance";
    copy.status = "CHECKED_OUT";
    int days = switch (patron.membership) {
        case STUDENT -> 14;
        case FACULTY -> 28;
        case GUEST -> 7;
    };
    // fine math on return was another switch in the same class
    System.out.println("email " + patron.email);
    return "ok";
}
```

Return, renew, and hold lived in the same class. Copy status was a string. Fines were another `switch`. Notices were `System.out.println`. The controller called this class directly, so HTTP and rules were easy to tangle.

## After

| Before | After | What improved |
| --- | --- | --- |
| Membership `switch` for limits, days, and fines | `MembershipPolicyFactory` plus `FineStrategy` | A new membership is a new factory. Checkout and return do not grow a new branch. |
| Nested `if` for checkout | `CheckoutHandler` chain | Each rule is tested alone (`CheckoutChainTest`). |
| `copy.status = "CHECKED_OUT"` | `CopyState` | Illegal transitions throw. They are not a forgotten string. |
| `System.out.println` for mail | `CirculationEventBus` with two observers | Audit and notices stay in sync and can be read back over HTTP. |
| One method building the receipt with `+` | `Receipt` decorators | Fine and hold lines are optional wrappers. |
| Rules inside the controller | `CirculationFacade` and command objects | The controller maps HTTP. The command history shows each request. |
| Report strings built ad hoc | `TextReport.render` | Overdue and activity reports share one layout. |

## How a request moves now

`POST /api/circulation/checkout` → `CirculationController` → `CirculationFacade` → `CommandProcessor` → `CheckoutCommand` → chain, then state, then repository, then decorators, then observers → JSON `CheckoutView`.

Failures throw `CirculationException`. `ApiExceptionHandler` turns that into `{"error":"..."}` and the matching status. `CommandProcessor` still records `FAILED:` plus the message. Acceptance tests in `CirculationAcceptanceTest` cover the guest loan limit, the hold handoff, the late fine and payment, a second faculty renewal, a checkout that must not clear a reserved copy, and the command history.

## Later split

`CatalogService` had grown to register patrons, take payments, close accounts, and build reports. Those jobs are now separate. `CatalogService` keeps patrons, books, and copies. `PatronAccountService` takes payments and deactivates accounts. `ReportService` reads the audit log, notices, and the overdue and activity reports. Loan and hold lists are read through `CirculationFacade`.

`ReturnCommand.execute` calls `assessFine`, `closeLoan`, `handOffToNextHold`, and `buildReceipt` in that order. `GuestPenaltyFine` takes 200 cents for the first late day and 100 cents for each later day through its constructor. `CheckoutChainTest` calls `LibraryConfig.checkoutChain()` instead of building a second chain. A ready hold is fulfilled only when the patron checks out the copy reserved for them.
