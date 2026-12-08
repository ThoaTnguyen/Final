# Part 1 — Shelfwise context and requirements

## Context

Shelfwise is the circulation desk for one library branch. A librarian, or a small web client standing in for the desk, registers patrons, adds books and copies, checks copies out, takes them back, renews loans, and places holds. Fines, loan limits, and due dates depend on membership. The branch runs as **one program on one computer**. Catalog, loans, holds, notices, and reports share one process and one in-memory store.

That store sits behind repository interfaces. A later database would replace the in-memory classes and would not change the desk workflow.

## Requirements

1. The system is one deployable Spring Boot application (`LibraryApplication`).
2. A patron is a student, a faculty member, or a guest. Each type has its own loan limit, loan length, renewal limit, fine rule, and balance that blocks the next checkout.
3. A copy is available, checked out, or on hold. Only the patron a hold is reserved for can check that copy out. The ready hold is fulfilled only when that reserved copy is checked out.
4. A hold is for a title, and only when no copy of that title is on the shelf.
5. Returning a copy with a waiting hold reserves the copy for the next patron and tells them it is ready.
6. An overdue return charges the patron with that membership's fine rule.
7. A patron with a blocking balance cannot check anything else out until they pay.
8. Open overdue loans and the audit trail can be printed as text reports.
9. Every successful or rejected desk command is recorded.
10. The same event updates an audit log and a patron notice list.
11. Invalid requests return a JSON `error` and an HTTP status. They do not change the loan.
12. Unit tests cover the rules. Acceptance tests drive the use cases through HTTP.

## Out of scope

Payments to a real bank, email delivery, a multi-branch catalog, and a durable database. Notices are stored so the desk can show them. The clock can be moved forward so fines can be demonstrated.
