# Part 1 — use cases

Actors: **Librarian** (the HTTP client) and **Patron** (a record the librarian acts for).

## UC-1 Register a patron

The librarian sends a name, email, and membership. The system stores an active patron with a zero balance and returns the new id. A duplicate email is rejected.

## UC-2 Add a title and a copy

The librarian sends ISBN, title, and author. The system stores the book. A second call adds a shelf copy in the available state. A duplicate ISBN is rejected.

## UC-3 Check out a copy

The librarian sends a patron id and a copy id. The system allows the loan only when the patron is active, the copy is available (or on hold for this patron), the patron is under the membership loan limit, and the balance is under the block threshold. It then creates a loan due today plus the membership's loan length, moves the copy to checked out, writes a receipt, and publishes a checkout event. A ready hold is fulfilled only when the patron checks out the reserved copy. Checking out a different copy of the same title leaves that reserved copy on hold.

## UC-4 Return a copy

The librarian sends a copy id. The system closes the open loan, charges a fine when the due date is before today, returns the copy to the shelf, and if someone is waiting, reserves the copy and marks that hold ready.

## UC-5 Renew a loan

The librarian sends a loan id. The system extends the due date by another loan period when the membership still has a renewal, the loan is not overdue, and nobody is waiting for the title. Faculty may renew twice. A third renewal is rejected.

## UC-6 Place a hold

The librarian sends a patron id and a book id. The system queues the patron when every copy is out or already held. If a copy is on the shelf, the system tells the librarian to check it out instead.

## UC-7 Pay a fine

The librarian sends an amount in cents, not more than the balance. The balance drops and a payment event is recorded. The patron can check out again when the balance is under the block threshold.

## UC-8 Read the desk

The librarian lists patrons, books, copies, loans, holds, policies, the audit log, notices, the command history, and the overdue and activity reports.

## Main success path for a hold

Grace wants Design Patterns. Ada has the only copy. Grace places a hold. Ada returns it. The copy becomes on hold for Grace. Ada cannot take it back. Grace checks it out.
