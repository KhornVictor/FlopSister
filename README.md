# Task 1 - Actors and System Boundary

Task 1 identifies who and what sits outside the **Campus Library System**, classifies each actor as primary or supporting, defines the system boundary and out-of-scope items, and documents the context diagram.

### Deliverables

- [Actor and boundary analysis](actor.md)
- [Context diagram source](diagrams/context.puml)
- [Context diagram image](diagrams/context.png)

## Context Diagram

The context diagram shows the **Campus Library System** boundary (with no use cases yet), primary actors on the left, and supporting actors on the right.

![Context Diagram](diagrams/context.png)

## Candidate Classification

| Noun from R1–R10 | Actor / inside / not an actor | Reason |
|------------------|-------------------------------|--------|
| Student | actor (merged into Member) | Interacts with the system with the exact same goals as Staff (R1–R5, R9). |
| Staff | actor (merged into Member) | Shares identical borrowing, returning, and account privileges as Student (R1–R5, R9). |
| Member | actor | Generalized primary role representing both Students and Staff (R1–R5, R9). |
| Librarian | actor | Manages the catalogue, extends loans, and waives fines (R6, R7). |
| Visitor | actor | Unauthenticated user who searches the public catalogue (R9). |
| University IdP | actor | External identity provider that authenticates university cards via OpenID Connect (R1, R10). |
| CampusPay | actor | External payment gateway that processes online fine payments (R5). |
| Mail relay | actor | External university e-mail server that delivers system notifications (R8). |
| Time / Scheduler | actor (system) | Triggers automated daily checks for 2-day due-date reminders, expired holds, and overdue fines (R3, R4, R8). |
| Book / Copy | inside | Domain entity stored and tracked within the system's catalogue (R1–R3, R6). |
| Loan | inside | Internal business record tracking borrowed items and due dates (R1, R2, R4, R7). |
| Reservation | inside | Internal record representing a hold queue on a title (R3, R9). |
| Fine | inside | Internal financial record calculated and stored by the system (R4, R5, R7). |
| Database | inside | Internal persistence layer managed by the system; not an external user or service. |
| Desk terminal | not an actor | Hardware/UI channel used by Members or Librarians to access the system (R1, R2). |
| Kiosk | not an actor | Self-service hardware/UI channel through which Members interact with the system (R1, R2). |
| University card | not an actor | Physical credential token presented by a Member, not an independent agent (R1, R10). |
| Library director | not an actor | Project stakeholder from the case study background who never directly interacts with the system. |

## Actors

| ID | Actor | Kind (person/system) | Primary / Supporting | Goals or Service | Requirements |
|----|-------|----------------------|----------------------|------------------|--------------|
| A1 | Member (Student, Staff) | person | primary | Borrow books, return books, reserve books, pay fines, search catalogue, and view current loans, reservations, and fines. | R1–R5, R9 |
| A2 | Librarian | person | primary | Add, update, or withdraw titles and copies in the catalogue, extend loans, and waive fines with a reason. | R6, R7 |
| A3 | Visitor (anonymous) | person | primary | Search the public catalogue without authenticating. | R9 |
| A4 | University IdP | system | supporting | Authenticates university cards via OpenID Connect without exposing passwords to the library. | R1, R10 |
| A5 | CampusPay | system | supporting | Processes and confirms online fine payments. | R5 |
| A6 | Mail relay | system | supporting | Accepts outgoing notification payloads from the system and delivers e-mails to members. | R8 |
| A7 | Time | system | primary | Triggers scheduled batch checks for 2-day due-date reminders, expired 3-day holds, and daily late fees. | R3, R4, R8 |

## System Boundary: "Campus Library System"

### Inside the Boundary

- Catalogue management (titles, physical copies, availability statuses)
- Circulation engine (borrowing rules, fine-threshold checks, immediate returns, loan extensions)
- Reservation queue management (placing holds, tracking the 3-day pickup window)
- Fine calculation and waiver tracking (0.50/day accrual, > 10.00 borrow block, recorded waiver reasons)
- Notification orchestration (determining when reminders, hold alerts, and fine notices must be sent)

### Out of Scope

1. **Managing university user accounts and passwords:** Handled externally by the University IdP; the library system only consumes OpenID Connect tokens and never stores credentials (R10).
2. **Payment card processing and refunds:** Handled externally by CampusPay; the library system only initiates payment sessions and records payment confirmation (R5).
3. **Actual SMTP e-mail routing and inbox delivery:** Handled by the university mail relay; the library system only formats and dispatches messages to the relay (R8).
4. **Book procurement, vendor invoicing, and physical cataloging labels:** Library acquisitions and financial budgeting occur outside this circulation and catalogue system.
5. **Kiosk and terminal hardware/OS maintenance:** Physical card readers, touchscreens, and network infrastructure sit beneath the application boundary.

## Design Decisions and Justifications

- **Is the self-service kiosk an actor?** **No.** The kiosk (like the desk terminal) is an input/output device and user interface channel. The actual actor initiating the goal is the **Member** using the kiosk to borrow or return a book.
- **Is Time (the due-date reminder trigger) an actor?** **Yes (a primary system actor).** Requirements R3, R4, and R8 require autonomous time-driven behaviors (sending reminders 2 days before due dates, accruing 0.50/day late fines, and expiring 3-day holds) without any human clicking a button. Modeling `Time` as a primary system actor clearly triggers these scheduled use cases.
- **Is the anonymous visitor an actor?** **Yes.** Requirement R9 explicitly distinguishes unauthenticated users ("anonymous visitors can only search") from authenticated Members. Modeling `Visitor` as a separate primary actor captures this distinct permission boundary cleanly.

---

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


---
## Task 4 - Fully Dressed Use Case Specifications

Task 4 provides fully dressed use case specifications for three important functions of the Campus Library System. The specifications follow the Cockburn-style use case template.

### Use Case Specifications

| ID | Use Case | Description |
|---|---|---|
| UC-01 | Borrow book | Describes how a Member borrows an available library book. |
| UC-02 | Return book | Describes how a Member returns a borrowed book, including late returns and damaged copies. |
| UC-04 | Pay fine | Describes how a Member pays an outstanding library fine through CampusPay or, subject to policy confirmation, at the library desk. |

### Specification Files

The detailed specifications are located in the `specs/` directory:

- `specs/UC-01-borrow-book.md`
- `specs/UC-02-return-book.md`
- `specs/UC-04-pay-fine.md`

Each specification includes:
- Scope, level, primary actor, and goal.
- Stakeholders and their interests.
- Preconditions, minimal guarantee, and success guarantee.
- Trigger and main success scenario.
- Extensions and alternative flows.
- Special requirements.
- Related business rules and open issues.

### Gherkin Feature Files

Gherkin feature files describe the expected system behaviour for borrowing and returning books.

- `specs/UC-01-borrow-book.feature`
- `specs/UC-02-return-book.feature`

These files include Background conditions and scenarios using Given, When, and Then steps to describe normal and alternative behaviour.

### Related Business Rules

The specifications reference the following business rules:

- **R3:** Book reservations are held for three days.
- **R4:** Overdue fines are calculated at 0.50 per day. Members with outstanding fines above 10.00 cannot borrow books.
- **R5:** Online fine payments are processed through CampusPay.
- **R10:** Member authentication is handled through the University IdP. The library does not store passwords.

## Task 5 — Traceability and Review

### Deliverables

- [Requirement traceability matrix](traceability.md)
- [Use case diagram review](review.md)
- [Final PlantUML source](diagrams/library-final.puml)
- [Final use case diagram](diagrams/library-final.png)

### Final Use Case Diagram

![Final Use Case Diagram](diagrams/library-final.png)

### Six-Point Use Case Diagram Checklist

- [x] **1. System boundary:** The boundary is drawn and named Campus Library System.
- [x] **2. Use case goals:** Use cases represent meaningful goals or required shared behavior rather than implementation details.
- [x] **3. Actors:** Actors represent external roles and systems. Primary actors are positioned on the left and supporting actors on the right.
- [x] **4. Relationships:** Include, extend and generalization relationships use correct semantics and arrow directions.
- [x] **5. Readability:** The diagram contains 12 clearly labelled use cases. Some long association lines remain due to automatic layout.
- [x] **6. Traceability:** All use cases have stable, visible identifiers from UC-01 to UC-12.

### Validation Results

| Check | Result |
|---|---|
| PlantUML version | 1.2026.10 |
| Java version | OpenJDK 25.0.4.1 |
| Syntax validation (-checkonly) | PASS — Exit code 0 |
| PNG generation | PASS |
| Use case count (8–12) | PASS — 12 |
| Requirement traceability | R1–R10 mapped |
| Planned JUnit 6 test classes | 12 |
| Planned scenario test methods | 15 |
| Reviewed UML mistakes | 14 |

### Rendering Instructions

Run the following commands from the repository root with PlantUML installed at tools/plantuml.jar:

```powershell
java -jar tools/plantuml.jar -checkonly diagrams/library-final.puml
java -jar tools/plantuml.jar -tpng diagrams/library-final.puml
```

### Corrections Completed

- Added fine-issued email notifications to UC-02 and its Gherkin scenario.
- Added the Mail relay association to UC-02.
- Added mandatory authentication to UC-12.
- Removed the unsupported Mail relay association from UC-04.
- Added visible use case identifiers.
- Added the time stereotype to the scheduled reminder actor.
- Improved actor placement and diagram readability.

### Open Questions

- **OQ-01:** Formal requirement approval for UC-12 Request purchase.
- **OQ-02:** Confirmation of the library's cash-payment policy.

Both questions are documented in traceability.md.

### Task 5 Acceptance Checklist

- [x] Traceability matrix covers R1–R10 against all use case IDs.
- [x] Every use case has a planned JUnit 6 test class.
- [x] Scenario test methods are defined for UC-01, UC-02 and UC-04.
- [x] Forward and backward traceability findings are documented.
- [x] Findings are addressed through corrections or documented open questions.
- [x] Review contains at least eight distinct UML mistakes with concrete fixes.
- [x] Final PlantUML diagram passes syntax validation.
- [x] Final diagram contains 8–12 use cases with stable IDs.
- [x] Final PNG is generated.
- [x] Six-point diagram checklist is documented.

The JUnit 6 tests are planned and have not been implemented or executed.
