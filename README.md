# Task 2 - Use Case Identification

## Use Case Diagram

The use case diagram shows the main functions of the Campus Library System and the actors who interact with it.

![Use Case Diagram](diagrams/library-v1.png)

## Use Case List

| ID | Use Case | Primary Actor | Goal | Requirements |
|---|---|---|---|---|
| UC-01 | Borrow book | Member | Borrow an available book from the library. | R1, R4, R10 |
| UC-02 | Return book | Member | Return a borrowed book to the library. | R2 |
| UC-03 | Reserve book | Member | Reserve a book that is currently unavailable. | R3 |
| UC-04 | Pay fine | Member | Pay a fine for an overdue book. | R4, R5 |
| UC-05 | Search catalogue | Member, Visitor | Find books in the library catalogue. | R9 |
| UC-06 | View my account | Member | View personal library account information. | R9 |
| UC-07 | Manage catalogue | Librarian | Add, update, or remove catalogue records. | R6 |
| UC-08 | Extend loan | Librarian | Extend the borrowing period of a book. | R7 |
| UC-09 | Waive fine | Librarian | Waive a member's fine when appropriate. | R7 |
| UC-10 | Send due-date reminders | Time | Send reminders about upcoming due dates. | R8 |

---

## Task 3 - Include, Extend and Generalization

### Use Case Diagram

The following diagram refactors the original library use case model by introducing authentication as a shared subfunction, optional fine payment during book return, and actor generalization.

![Task 3 Use Case Diagram](diagrams/library-v2.png)

### New Use Case

| ID | Use Case | Primary Actor | Goal |
|---|---|---|---|
| UC-11 | Authenticate | Member | Verify a member's identity through the University IdP. |
| UC-12 | Request purchase | Staff | Suggest titles for the library to consider purchasing. |

### Relationship Justification

The following table explains every include, extend, and actor generalization relationship in the diagram.

| Relationship | From -> To | Reason | Alternative considered |
|---|---|---|---|
| `<<include>>` | Borrow book -> Authenticate | Borrowing requires the member's identity to be verified under R10. | Duplicating authentication steps inside Borrow book would repeat the same behavior. |
| `<<include>>` | Return book -> Authenticate | Returning a book requires identifying the member and their borrowing record. | Duplicating authentication steps inside Return book would create unnecessary repetition. |
| `<<include>>` | Reserve book -> Authenticate | Reserving a book requires an identified member. | Keeping authentication separate without including it would make the required behavior less explicit. |
| `<<include>>` | Pay fine -> Authenticate | Paying a fine requires identifying the member and their outstanding fine. | Duplicating authentication steps inside Pay fine would repeat shared behavior. |
| `<<include>>` | View my account -> Authenticate | Viewing personal account information requires verifying the member's identity. | Allowing anonymous access would expose personal account information. |
| `<<extend>>` | Pay fine -> Return book | Under R4, paying an outstanding fine is optional when a member returns a late book. The extension point is `fine outstanding`. | Using `<<include>>` would incorrectly make payment mandatory for every book return. Pay fine also remains directly accessible to Member. |
| Actor generalization | Student -> Member | Student is a specialized type of Member and inherits the general member use cases. | Duplicating all Member associations for Student would create unnecessary relationships. |
| Actor generalization | Staff -> Member | Staff is also a specialized type of Member and inherits the general member use cases. Staff additionally has the Request purchase use case. | Modeling Staff as an unrelated actor would duplicate common member behavior. |

### Rejected Relationship

| Relationship | From -> To | Reason | Alternative considered |
|---|---|---|---|
| Use case generalization (rejected) | Pay fine online / Pay at desk -> Pay fine | Both methods share the goal of paying a fine, but their payment steps and participating systems differ. Online payment uses CampusPay, while cash payment is recorded by a Librarian. | Keep them as alternative scenarios within Pay fine (UC04), as described in the R5 specification, instead of creating specialized child use cases. |

### Additional Design Decisions

- University IdP is associated only with Authenticate (UC11). This avoids repeating identity-provider relationships across multiple use cases.
- Search catalogue (UC05) does not include Authenticate because Visitor can search the public catalogue without logging in.
- Staff is directly associated with Request purchase (UC12), which represents suggesting titles rather than performing the actual procurement process.
- Member remains directly associated with Pay fine (UC04), so members can pay fines independently of returning a book.
- Librarian is associated with Pay fine to support recording cash payments at the desk.
- CampusPay remains associated with Pay fine for online payments.

### Relationship Summary

| Relationship type | Count |
|---|---:|
| Include | 5 |
| Extend | 1 |
| Actor generalization | 2 |
| Rejected use-case generalization | 1 |
