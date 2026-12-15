# Actors and boundary - Campus Library System

## Candidates

| Noun from R1-R10 | Actor / inside / not an actor | Reason |
|------------------|-------------------------------|--------|
| Student          | actor (merged into Member)    | Interacts with the system with the exact same goals as Staff (R1-R5, R9). |
| Staff            | actor (merged into Member)    | Shares identical borrowing, returning, and account privileges as Student (R1-R5, R9). |
| Member           | actor                         | Generalized primary role representing both Students and Staff (R1-R5, R9). |
| Librarian        | actor                         | Manages the catalogue, extends loans, and waives fines (R6, R7). |
| Visitor          | actor                         | Unauthenticated user who searches the public catalogue (R9). |
| University IdP   | actor                         | External identity provider that authenticates university cards via OpenID Connect (R1, R10). |
| CampusPay        | actor                         | External payment gateway that processes online fine payments (R5). |
| Mail relay       | actor                         | External university e-mail server that delivers system notifications (R8). |
| Time / Scheduler | actor (optional/system)       | Triggers automated daily checks for 2-day due-date reminders and overdue fines (R4, R8). |
| Book / Copy      | inside                        | Domain entity stored and tracked within the system's catalogue (R1-R3, R6). |
| Loan             | inside                        | Internal business record tracking borrowed items and due dates (R1, R2, R4, R7). |
| Reservation      | inside                        | Internal record representing a hold queue on a title (R3, R9). |
| Fine             | inside                        | Internal financial record calculated and stored by the system (R4, R5, R7). |
| Database         | inside                        | Internal persistence layer managed by the system; not an external user or service. |
| Desk terminal    | not an actor                  | Hardware/UI channel used by Members or Librarians to access the system (R1, R2). |
| Kiosk            | not an actor                  | Self-service hardware/UI channel through which Members interact with the system (R1, R2). |
| University card  | not an actor                  | Physical credential token presented by a Member, not an independent agent (R1, R10). |
| Library director | not an actor                  | Project stakeholder from the case study background who never directly interacts with the system. |

## Actors

| Id | Actor | Kind (person/system) | Primary / supporting | Goals or service | From |  
|----|-------|----------------------|----------------------|------------------|------|
| A1 | Member | person | primary | Borrow books, return books, reserve books, pay fines, search catalogue, and view current loans/reservations/fines | R1-R5, R9 |
| A2 | Librarian | person | primary | Add/update/withdraw titles and copies in the catalogue, extend loans, and waive fines with a reason | R6, R7 |
| A3 | Visitor | person | primary | Search the public catalogue without authenticating | R9 |
| A4 | University IdP | system | supporting | Authenticates university cards via OpenID Connect without exposing passwords to the library | R1, R10 |
| A5 | CampusPay | system | supporting | Processes and confirms online fine payments | R5 |
| A6 | Mail relay | system | supporting | Accepts outgoing notification payloads from the system and delivers e-mails to members | R8 |
| A7 | Time | system | primary | Triggers scheduled batch checks for 2-day due-date reminders, expired 3-day holds, and daily late fees | R3, R4, R8 |

## Boundary: "Campus Library System"

**Inside:**

- Catalogue management (titles, physical copies, availability statuses)
- Circulation engine (borrowing rules, fine-threshold checks, immediate returns, loan extensions)
- Reservation queue management (placing holds, tracking the 3-day pickup window)
- Fine calculation and waiver tracking (0.50/day accrual, > 10.00 borrow block, recorded waiver reasons)
- Notification orchestration (determining when reminders, hold alerts, and fine notices must be sent)

**Out of scope (with reason):**

1. **Managing university user accounts and passwords:** Handled externally by the University IdP; the library system only consumes OpenID Connect tokens and never stores credentials (R10).
2. **Payment card processing and refunds:** Handled externally by CampusPay; the library system only initiates payment sessions and records payment confirmation (R5).
3. **Actual SMTP e-mail routing and inbox delivery:** Handled by the university mail relay; the library system only formats and dispatches messages to the relay (R8).
4. **Book procurement, vendor invoicing, and physical cataloging labels:** Library acquisitions and financial budgeting occur outside this circulation and catalogue system.
5. **Kiosk and terminal hardware/OS maintenance:** Physical card readers, touchscreens, and network infrastructure sit beneath the application boundary.

## Design Decisions & Justifications

- **Is the self-service kiosk an actor?** **No.** The kiosk (like the desk terminal) is an input/output device and user interface channel. The actual actor initiating the goal is the **Member** using the kiosk to borrow or return a book.
- **Is Time (the due-date reminder trigger) an actor?** **Yes (a primary system actor).** Requirements R3, R4, and R8 require autonomous time-driven behaviors (sending reminders 2 days before due dates, accruing 0.50/day late fines, and expiring 3-day holds) without any human clicking a button. Modeling `Time` as a primary system actor clearly triggers these scheduled use cases. *(Note: If your instructor prefers strictly external systems, `Time` can be omitted from `context.puml` while keeping the core 6 actors A1–A6).*
- **Is the anonymous visitor an actor?** **Yes.** Requirement R9 explicitly distinguishes unauthenticated users ("anonymous visitors can only search") from authenticated Members. Modeling `Visitor` as a separate primary actor captures this distinct permission boundary cleanly.
