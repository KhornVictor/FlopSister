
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
