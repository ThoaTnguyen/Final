# Part 1 — refactoring

Commit `8bb35ac` already contained the pattern classes: facade, command, chain, strategy, state, observer, and decorator. The changes below are the six commits after that. Each "before" snippet is from `8bb35ac`. Each "after" snippet is the current code.

## How a request moves now

`POST /api/circulation/checkout` → `CirculationController` → `CirculationFacade` → `CommandProcessor` → `CheckoutCommand` → chain, then state, then repository, then decorators, then observers → JSON `CheckoutView`.

Failures throw `CirculationException`. `ApiExceptionHandler` turns that into `{"error":"..."}` and the matching status. `CommandProcessor` records `FAILED:` plus the message. Acceptance tests in `CirculationAcceptanceTest` cover the guest loan limit, the hold handoff, the late fine and payment, a second faculty renewal, a checkout that must not clear a reserved copy, and the command history.

## Split CatalogService by responsibility

**Problem.** `CatalogService` registered patrons, took payments, closed accounts, listed loans and holds, and built the audit, notice, and report text.

**Before** (`8bb35ac`, `CatalogService`)

```java
public PatronView pay(String patronId, int amountCents) { /* ... */ }
public PatronView deactivate(String patronId) { /* ... */ }
public List<LoanView> loans() { /* ... */ }
public String overdueReport() { /* ... */ }
public String activityReport() { /* ... */ }
```

**After** (current code)

```java
// CatalogService keeps patrons, books, and copies.
public PatronView register(String name, String email, MembershipType membership) { /* ... */ }

// PatronAccountService
public PatronView pay(String patronId, int amountCents) { /* ... */ }
public PatronView deactivate(String patronId) { /* ... */ }

// ReportService
public String overdueReport() { /* ... */ }

// CirculationFacade
public List<LoanView> loans() { /* ... */ }
public List<HoldView> holds() { /* ... */ }
```

**Why it is better.** A change to payments or reports no longer edits the class that registers patrons and books.

**Commit:** `refactor(part1): split CatalogService by responsibility`

## Extract steps from ReturnCommand.execute

**Problem.** `ReturnCommand.execute` assessed the fine, closed the loan, handed the copy to the next hold, built the receipt, and published events in one method.

**Before** (`8bb35ac`)

```java
public ReturnView execute() {
    // load loan, patron, copy, and book
    int fine = policy.fineStrategy().assessCents(daysLate);
    if (fine > 0) {
        patron.charge(fine);
    }
    loan.close(deps.clock().today(), fine);
    copy.returnCopy();
    // reserve the next hold, build the receipt, publish events
}
```

**After** (current code)

```java
public ReturnView execute() {
    FineAssessment fine = assessFine(patron, loan, policy);
    closeLoan(loan, copy, fine.cents());
    Optional<Hold> next = handOffToNextHold(copy, book);
    Receipt receipt = buildReceipt(loan, book, fine.cents(), next);
    publishReturn(patron, book, policy, fine);
    return new ReturnView(loan.id(), copy.id(), book.title(), fine.cents(),
            patron.balanceCents(), copy.status().name(), receipt.text());
}
```

**Why it is better.** The order of the return is visible in `execute`, and each step has one job.

**Commit:** `refactor(part1): extract steps from ReturnCommand.execute`

## Pass guest fine rates into GuestPenaltyFine

**Problem.** The guest fine was fixed at 200 cents for the first late day and 100 cents for each later day inside `assessCents`.

**Before** (`8bb35ac`)

```java
public int assessCents(int daysLate) {
    if (daysLate <= 0) {
        return 0;
    }
    return 200 + (daysLate - 1) * 100;
}
```

`GuestPolicyFactory` called `new GuestPenaltyFine()`.

**After** (current code)

```java
public GuestPenaltyFine(int firstDayCents, int extraDayCents) {
    this.firstDayCents = firstDayCents;
    this.extraDayCents = extraDayCents;
}

public int assessCents(int daysLate) {
    if (daysLate <= 0) {
        return 0;
    }
    return firstDayCents + (daysLate - 1) * extraDayCents;
}
```

`GuestPolicyFactory` calls `new GuestPenaltyFine(200, 100)`. The name is still `guest-penalty-200-plus-100`.

**Why it is better.** The rates live at the place that chooses the guest policy, and the fine class can be tested with other numbers.

**Commit:** `refactor(part1): pass guest fine rates into GuestPenaltyFine`

## Test the real checkout chain

**Problem.** `CheckoutChainTest` built its own chain, so a change to `LibraryConfig.checkoutChain()` would not be what the test ran.

**Before** (`8bb35ac`)

```java
chain = new PatronActiveHandler();
chain.link(new CopyEligibleHandler())
        .link(new LoanLimitHandler())
        .link(new FineBlockHandler());
```

**After** (current code)

```java
chain = new LibraryConfig().checkoutChain();
```

**Why it is better.** The test runs the same chain the application builds.

**Commit:** `refactor(part1): test the real checkout chain`

## Really test the second faculty renewal

**Problem.** The test name said a second faculty renewal is allowed, but the test renewed only once.

**Before** (`8bb35ac`)

```java
ResponseEntity<String> renewed = rest.postForEntity(
        "/api/circulation/renew", new RenewRequest(loanId), String.class);
assertThat(renewed.getStatusCode()).isEqualTo(HttpStatus.OK);
assertThat(mapper.readTree(renewed.getBody()).get("renewalCount").asInt()).isEqualTo(1);
```

**After** (current code)

```java
ResponseEntity<String> renewedAgain = rest.postForEntity(
        "/api/circulation/renew", new RenewRequest(loanId), String.class);
assertThat(mapper.readTree(renewedAgain.getBody()).get("renewalCount").asInt()).isEqualTo(2);

ResponseEntity<String> blocked = rest.postForEntity(
        "/api/circulation/renew", new RenewRequest(loanId), String.class);
assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
assertThat(blocked.getBody()).contains("Renewal limit reached");
```

**Why it is better.** Faculty policy allows two renewals. The test now checks the second success and the third rejection.

**Commit:** `test(part1): really test the second faculty renewal`

## Fulfill a hold only with the reserved copy

**Problem.** Checkout fulfilled any ready hold for that patron and book after `copy.checkout`. Checking out a different copy of the same book cleared the hold and released the reserved copy.

**Before** (`8bb35ac`)

```java
copy.checkout(patron.id());
deps.holds().findReady(book.id(), patron.id()).ifPresent(hold -> hold.fulfill());
```

**After** (current code)

```java
boolean claimingReservedCopy = copy.status() == CopyStatus.ON_HOLD
        && patron.id().equals(copy.holdPatronId());
copy.checkout(patron.id());
if (claimingReservedCopy) {
    deps.holds().findReady(book.id(), patron.id()).ifPresent(hold -> hold.fulfill());
}
```

The flag is saved before `checkout`, because checkout clears `holdPatronId`. `CirculationAcceptanceTest.checkingOutAnotherCopyLeavesTheReservedCopyOnHold` covers the other copy.

**Why it is better.** The reserved copy stays on hold until that patron checks out that copy.

**Commit:** `fix(part1): only fulfill a hold with the reserved copy`

## Future work

These are still in the current code.

- `PatronAccountService.pay` updates the balance outside the lock that `CommandProcessor.execute` holds, so a payment can overlap a checkout or a return.
- `ReturnCommand.buildReceipt` passes `countWaiting(...) + 1` into the hold line, so the number on the receipt can be one higher than the waiting list.
- `IdGenerator` is one enum for the whole process, and nothing resets it between tests.
- `ApiExceptionHandler.unexpected` puts `ex.getMessage()` into `Map.of`. A null message fails inside the handler.
