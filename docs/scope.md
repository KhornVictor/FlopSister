# Scope Document — ITC Campus Library System (with Inter-Library Loans)

**Version:** 1.0 (Consortium Meeting Draft) · **Date:** 2026-12-22 · **Boundary:** `Campus Library System`

## 1. Purpose and Business Goals

The ITC Campus Library serves approximately 6,000 students and 400 staff across two buildings and is replacing its spreadsheet and paper card file with the **Campus Library System**. Following ITC's decision to join a regional library consortium, this document defines the system scope—including inter-library loans (ILL)—for review at the consortium meeting.

**Business goals:**
- **BG-1 Self-service circulation:** Enable desk-terminal and kiosk borrowing and returning (`UC-01`, `UC-02`, `UC-11`) with immediate status updates and lower desk queuing.
- **BG-2 Reliable reservations and fines:** Automate 3-day holds (`UC-03`), overdue fine accrual and blocking (`UC-02`, `UC-04`, `UC-09`), and 2-day due-date reminders (`UC-10`) to cut "is my book back yet?" inquiries.
- **BG-3 Staff-maintained catalogue:** Let librarians maintain titles and physical copies (`UC-07`) and handle exceptions with audit reasons (`UC-08`, `UC-09`), while keeping public search open (`UC-05`).
- **BG-4 Consortium resource sharing:** Let members request titles ITC does not own (`UC-13`), let librarians receive and return partner items (`UC-14`, `UC-15`), and let partner libraries borrow eligible ITC copies via the consortium's ILL Hub API (`UC-16`).

## 2. Actors

| ID | Actor | Kind | Role | Key Use Cases |
|----|-------|------|------|---------------|
| A1 | Member *(generalizes Student, Staff)* | Person | Primary | `UC-01`–`UC-06`, `UC-13`; Staff adds `UC-12` |
| A2 | Librarian | Person | Primary / Supporting | `UC-07`–`UC-09`, `UC-14`–`UC-16`; provisional desk support for `UC-04` (`OQ-02`) |
| A3 | Visitor *(anonymous)* | Person | Primary | `UC-05` |
| A4 | University IdP | System | Supporting | `UC-11` (OpenID Connect card auth for `UC-01`–`UC-04`, `UC-06`, `UC-12`, `UC-13`) |
| A5 | CampusPay | System | Supporting | `UC-04` (online fine payments) |
| A6 | Mail relay | System | Supporting | `UC-02`, `UC-03`, `UC-10`, `UC-13`, `UC-14` (e-mail delivery) |
| A7 | Time *(scheduler)* | System | Primary *(trigger)* | `UC-10` (scheduled reminders) |
| A8 | Partner library *(via ILL Hub)* | System | **Primary & Supporting** | Primary: `UC-16`; Supporting: `UC-13`, `UC-14`, `UC-15` |

*Core external actor set matches `actor.md` (`A1`–`A6`) plus the scheduled trigger (`A7`, shown as `<<time>>` in `diagrams/library-final.puml`) and the new consortium actor (`A8`, modeled in `diagrams/ill.puml`).*

## 3. In-Scope Use Cases (`UC-01`–`UC-16`)

Grouped by package (see `diagrams/packages.puml` and `diagrams/ill.puml`). Priority follows MoSCoW (`Must` / `Should` / `Could`).

| ID | Name | Package | Primary Actor | One-Line Goal | Priority | Reqs |
|----|------|---------|---------------|---------------|----------|------|
| `UC-01` | Borrow book | Circulation | Member | Borrow an available copy using a university card (blocked if fines > 10.00). | Must | R1, R3, R4, R10 |
| `UC-02` | Return book | Circulation | Member | Return a borrowed copy, close the loan immediately, and raise a fine if late. | Must | R2, R4, R8, R10 |
| `UC-03` | Reserve book | Circulation | Member | Reserve a title currently on loan and hold it for 3 days once available. | Must | R3, R8, R10 |
| `UC-04` | Pay fine | Payments | Member | Pay an outstanding fine via CampusPay (or desk cash pending `OQ-02`). | Must | R4, R5, R10 |
| `UC-05` | Search catalogue | Catalogue | Member, Visitor | Search titles and copy availability without requiring login. | Must | R9 |
| `UC-06` | View my account | Circulation | Member | Inspect active loans, reservations, and outstanding fines. | Must | R9, R10 |
| `UC-07` | Manage catalogue | Catalogue | Librarian | Add titles/copies, update metadata, and withdraw damaged copies. | Must | R6 |
| `UC-08` | Extend loan | Circulation | Librarian | Extend a loan's due date while recording a mandatory reason. | Should | R7 |
| `UC-09` | Waive fine | Payments | Librarian | Waive part or all of a fine while recording a mandatory reason. | Should | R4, R7 |
| `UC-10` | Send due-date reminders | Notifications | Time | Dispatch e-mail reminders 2 days before loan due dates. | Must | R8 |
| `UC-11` | Authenticate | Identity | Member *(via IdP)* | Verify university card identity via University IdP without storing passwords. | Must | R1, R10 |
| `UC-12` | Request purchase | Catalogue | Staff | Suggest a new title for acquisition (subject to `OQ-01`). | Could | *(OQ-01)*, R10 |
| `UC-13` | Request inter-library loan | Inter-library loans | Member | Request a title ITC does not own via the consortium ILL Hub API. | Must | R10, R11 |
| `UC-14` | Receive partner item | Inter-library loans | Librarian | Log receipt of a partner copy, set due date, and notify the requesting member. | Must | R8, R12 |
| `UC-15` | Return partner item | Inter-library loans | Librarian | Dispatch a partner item back via ILL Hub; extend to `UC-04` if overdue. | Must | R4, R13 |
| `UC-16` | Lend copy to partner | Inter-library loans | Partner library | Fulfill an incoming consortium lending request for an eligible ITC copy. | Should | R14 |

## 4. Out of Scope

1. **Managing university accounts and passwords:** Owned by the University IdP; `UC-11` consumes OpenID Connect tokens only (R10).
2. **Payment card processing, chargebacks, and refunds:** Handled externally inside CampusPay; `UC-04` records confirmed outcomes only (R5).
3. **SMTP routing, inbox delivery, and bounce handling:** Delegated to the university Mail relay; `UC-02`, `UC-03`, `UC-10`, `UC-13`, and `UC-14` only queue messages (R8).
4. **Book acquisition, vendor POs, and invoicing:** Procurement stays outside the system; `UC-12` records suggestions only.
5. **Kiosk and terminal hardware/OS maintenance:** Card readers, touchscreens, and campus networking sit beneath the application boundary.
6. **Physical shipping, courier contracts, and parcel tracking:** Consortium logistics are managed outside `UC-14`–`UC-16`; the system stores dispatch/receipt events only.
7. **Inter-institution financial settlement and partner catalogues:** Consortium fee reconciliation and partner libraries' internal inventory databases remain external to ITC.

## 5. Assumptions and Dependencies

- **University IdP (dependency, `UC-11`):** Must expose OpenID Connect endpoints with stable member identifiers and card status; ITC never stores credentials.
- **CampusPay (dependency, `UC-04`):** Must expose idempotent payment initiation and status verification callbacks so unreachable/declined flows leave balances intact.
- **Mail relay (dependency, `UC-02`, `UC-03`, `UC-10`, `UC-13`, `UC-14`):** Must accept asynchronous outbound mail payloads and retry transient delivery failures.
- **Consortium ILL Hub API (dependency, `UC-13`–`UC-16`):** Must provide authenticated system-to-system endpoints (API key/OAuth, separate from `UC-11`) for availability checks, request forwarding, and dispatch/receipt status updates.
- **Loan and fine policy assumptions:** Provisional 28-day local loan period (`UC-01`), 3-day pickup hold (`UC-03`, `UC-14`), 0.50/day overdue fine with > 10.00 borrow block (`UC-01`, `UC-02`, `UC-04`, `UC-15`), and deterministic `java.time.Clock` injection for automated tests (`UC-10`, `UC-03`).

## 6. Open Questions

| ID | Question | Impacted Use Cases | Owner | Status |
|----|----------|--------------------|-------|--------|
| `OQ-01` | Should `UC-12 Request purchase` be formally promoted into the baselined requirements after the director interview? | `UC-12` | Library Director | Open |
| `OQ-02` | Are cash fine payments at the library desk officially supported, or must all payments go through CampusPay? | `UC-04` | Head Librarian & Finance | Open |
| `OQ-03` | What consortium SLA, maximum loan duration, and inter-library overdue fee apply when partner items are kept late? | `UC-13`–`UC-16` | Consortium Coordinator | Open |
| `OQ-04` | May Students escalate an unavailable ILL title to `UC-12 Request purchase`, or is escalation restricted to Staff? | `UC-12`, `UC-13` | Library Director & Head Librarian | Open |

## 7. Next Steps for Delivery

- Confirm `OQ-01`–`OQ-04` at the consortium meeting and baseline `R11`–`R14` alongside `R1`–`R10`.
- Implement the tagged JUnit 6 skeleton tests in `src/test/java/edu/itc/library/usecases/` (see `traceability.md`), starting with `Must` use cases (`./mvnw test -Dgroups=UC-01`, `./mvnw test -Dgroups=UC-13`).
