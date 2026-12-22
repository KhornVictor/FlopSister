# Task 5 & Challenge — Traceability Matrix

## 1. Inter-library loan requirements (Challenge: R11–R14)

| ID | Requirement |
|----|-------------|
| R11 | Authenticated members may request a title the campus library does not own via the consortium's ILL Hub API; unavailable titles notify the member via the Mail relay, and unreachable Hub requests are queued for retry. |
| R12 | Librarians record receipt of incoming partner items, set the hold/due dates, and queue an arrival e-mail notification to the requesting member (3-day hold window, aligned with R3). |
| R13 | Librarians record dispatch/return of partner items back to the owning partner library via the ILL Hub; overdue partner items incur an overdue fine (aligned with R4/R5, paid via `UC-04`). |
| R14 | Partner libraries may request to borrow an eligible campus library copy through the ILL Hub API; the library verifies availability, records the outgoing inter-library loan, and notifies the partner library via the ILL Hub. |

## 2. Requirement-to-use-case matrix (`R1`–`R14` × `UC-01`–`UC-16`)

Scope: Campus Library System (including the Inter-library loans subsystem)

- `x`: Requirement covered by a use case.
- `x(na)`: Requirement covered by a specific extension or conditional flow.
- Empty cell: No direct relationship.

| Req | UC01 | UC02 | UC03 | UC04 | UC05 | UC06 | UC07 | UC08 | UC09 | UC10 | UC11 | UC12 | UC13 | UC14 | UC15 | UC16 | Test class (JUnit 6) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| R1 | x | | | | | | | | | | x | | | | | | BorrowBookTest, AuthenticateTest |
| R2 | | x | | | | | | | | | | | | | | | ReturnBookTest |
| R3 | x(6a) | | x | | | | | | | | | | | x | | | BorrowBookTest, ReserveBookTest, ReceivePartnerItemTest |
| R4 | x(4a) | x(6a) | | x | | | | | x | | | | | | x(ext) | | BorrowBookTest, ReturnBookTest, PayFineTest, WaiveFineTest, ReturnPartnerItemTest |
| R5 | | | | x | | | | | | | | | | | | | PayFineTest |
| R6 | | | | | | | x | | | | | | | | | | ManageCatalogueTest |
| R7 | | | | | | | | x | x | | | | | | | | ExtendLoanTest, WaiveFineTest |
| R8 | | x(6a) | x | | | | | | | x | | | x(3a) | x | | | ReturnBookTest, ReserveBookTest, DueDateReminderTest, RequestInterLibraryLoanTest, ReceivePartnerItemTest |
| R9 | | | | | x | x | | | | | | | | | | | SearchCatalogueTest, ViewAccountTest |
| R10 | x | x | x | x | | x | | | | | x | x | x | | | | AuthenticateTest and authenticated use-case tests |
| R11 | | | | | | | | | | | | x(3a) | x | | | | RequestInterLibraryLoanTest, RequestPurchaseTest |
| R12 | | | | | | | | | | | | | | x | | | ReceivePartnerItemTest |
| R13 | | | | | | | | | | | | | | | x | | ReturnPartnerItemTest |
| R14 | | | | | | | | | | | | | | | | x | LendCopyToPartnerTest |

## 3. Traceability findings

### Forward traceability (`R → UC`)

| ID | Finding | Resolution | Status |
|---|---|---|---|
| F01 | R8 requires a fine-issued email, but the original UC-02 extension 6a did not explicitly send one. | Added a fine-issued email notification step to extension 6a, updated the corresponding Gherkin scenario, and associated the Mail relay with UC-02 in the final diagram. | Resolved |
| F02 | R3 requires reservation-ready notifications and a three-day reservation hold. | Both behaviors are mapped to UC-03 and included in ReserveBookTest coverage. | Addressed in design and test plan |
| F03 | R10 requires authentication for actions needing member identity, but the original UC-12 did not include UC-11. | Added the authentication include relationship from UC-12 to UC-11 in the final diagram. | Resolved |
| F04 | R8 requires reminders two days before the due date. | Retained UC-10, added the time stereotype to its triggering actor, and planned deterministic tests using an injected `java.time.Clock` and `Clock.fixed(...)`. | Addressed in design and test plan |
| F05 | R7 requires recording a reason for loan extensions and fine waivers. | Included reason-recording checks in ExtendLoanTest and WaiveFineTest. | Addressed in test plan |
| F06 | R10 requires member authentication for actions needing member identity, which now includes `UC-13`. | Added `UC13 ..> UC11 : <<include>>` in `diagrams/ill.puml` and `ext2aCardRejected()` in `RequestInterLibraryLoanTest`. | Resolved |
| F07 | R11 requires notifying the member when a title is unavailable in the consortium and retrying when the ILL Hub is unreachable. | Modeled `Mail relay` association on `UC-13` and specified extensions `3a` and `5a` in `specs/UC-13-request-ill.md` and `RequestInterLibraryLoanTest`. | Resolved |
| F08 | R13 requires overdue handling when returning a partner item. | Added `UC04 ..> UC15 : <<extend>> [partner item overdue]` in `diagrams/ill.puml` and `extPartnerItemOverdue()` in `ReturnPartnerItemTest`. | Resolved |

### Backward traceability (`UC → R`)

| ID | Finding | Resolution | Status |
|---|---|---|---|
| B01 | UC-12 Request purchase is not directly requested by R1–R10. | Retained it because Task 3 introduces it through an additional director interview. Recorded OQ-01 for formal scope confirmation. | Open — OQ-01 |
| B02 | UC-04 extension 3a introduces cash payment at the library desk, which is not specified by R5. | Recorded OQ-02. Cash payment remains provisional until the policy is confirmed. | Open — OQ-02 |
| B03 | The original diagram associated the Mail relay with UC-04, but the payment specification does not explicitly require an email. | Removed the unsupported association from the final diagram and associated the Mail relay with UC-02 for fine-issued notifications. | Resolved |
| B04 | `UC-12` extends `UC-13` when a title is unavailable in the consortium, but `UC-12` is currently restricted to Staff while `UC-13` is initiated by Member. | Recorded OQ-04 for the Library Director & Head Librarian to decide whether Students may escalate to `UC-12`. | Open — OQ-04 |
| B05 | `UC-16` accepts incoming consortium requests from `Partner library (via ILL Hub)` without `UC-11`. | Documented as a separate system-to-system API auth dependency (API key/OAuth) in `diagrams/ill.puml` and `docs/scope.md`; consortium SLA/fee terms tracked in OQ-03. | Open — OQ-03 |

### Use-case-to-test traceability (`UC → Test`)

Every use case (`UC-01`–`UC-16`) now has a tagged JUnit 6 skeleton test class in `src/test/java/edu/itc/library/usecases/`. All test method bodies intentionally call `fail("not implemented")` so Maven confirms test discovery and tag filtering (`./mvnw test -Dgroups=UC-nn`).

Time-dependent tests (`UC-03`, `UC-10`) will use an injected `java.time.Clock` and `Clock.fixed(...)` when implemented.

## 4. JUnit 6 test plan skeleton classes (`UC-01`–`UC-16`)

| Use case | Name | Package | Test class | Tags |
|---|---|---|---|---|
| UC-01 | Borrow book | Circulation | `BorrowBookTest` | `UC-01`, `R1`, `R3`, `R4`, `R10` |
| UC-02 | Return book | Circulation | `ReturnBookTest` | `UC-02`, `R2`, `R4`, `R8`, `R10` |
| UC-03 | Reserve book | Circulation | `ReserveBookTest` | `UC-03`, `R3`, `R8`, `R10` |
| UC-04 | Pay fine | Payments | `PayFineTest` | `UC-04`, `R4`, `R5`, `R10` |
| UC-05 | Search catalogue | Catalogue | `SearchCatalogueTest` | `UC-05`, `R9` |
| UC-06 | View my account | Circulation | `ViewAccountTest` | `UC-06`, `R9`, `R10` |
| UC-07 | Manage catalogue | Catalogue | `ManageCatalogueTest` | `UC-07`, `R6` |
| UC-08 | Extend loan | Circulation | `ExtendLoanTest` | `UC-08`, `R7` |
| UC-09 | Waive fine | Payments | `WaiveFineTest` | `UC-09`, `R4`, `R7` |
| UC-10 | Send due-date reminders | Notifications | `DueDateReminderTest` | `UC-10`, `R8` |
| UC-11 | Authenticate | Identity | `AuthenticateTest` | `UC-11`, `R1`, `R10` |
| UC-12 | Request purchase | Catalogue | `RequestPurchaseTest` | `UC-12`, `R10` |
| UC-13 | Request inter-library loan | Inter-library loans | `RequestInterLibraryLoanTest` | `UC-13`, `R10`, `R11` |
| UC-14 | Receive partner item | Inter-library loans | `ReceivePartnerItemTest` | `UC-14`, `R8`, `R12` |
| UC-15 | Return partner item | Inter-library loans | `ReturnPartnerItemTest` | `UC-15`, `R4`, `R13` |
| UC-16 | Lend copy to partner | Inter-library loans | `LendCopyToPartnerTest` | `UC-16`, `R14` |

## 5. Scenario test methods

### UC-01 — Borrow book (`BorrowBookTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 4a — Outstanding fine exceeds 10.00 | `ext4aFineAboveLimit()` |
| 6a — Copy is reserved for another Member | `ext6aCopyReserved()` |
| 6b — Copy is not available | `ext6bCopyUnavailable()` |

### UC-02 — Return book (`ReturnBookTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 4a — No active loan is found | `ext4aNoActiveLoan()` |
| 5a — Member reports that the copy is damaged | `ext5aDamagedCopy()` |
| 6a — Book is returned late | `ext6aLateReturn()` |

The late-return test must verify that the loan is closed, the fine is calculated at 0.50 per day, a fine-issued email is queued through the university Mail relay, and the return succeeds even if the fine remains unpaid.

### UC-04 — Pay fine (`PayFineTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 3a — Member chooses to pay at the library desk | `ext3aCashPayment()` |
| 4a — CampusPay is unreachable | `ext4aCampusPayUnreachable()` |
| 5a — CampusPay declines the payment | `ext5aPaymentDeclined()` |

The cash-payment test is provisional and depends on the resolution of `OQ-02`.

### UC-13 — Request inter-library loan (`RequestInterLibraryLoanTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 3a — Title is not available in the consortium | `ext3aTitleNotAvailable()` |
| 5a — ILL Hub unreachable: request queued for retry | `ext5aHubUnreachable()` |

### UC-14 — Receive partner item (`ReceivePartnerItemTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| Partner item arrives damaged | `extItemArrivesDamaged()` |
| ILL Hub acknowledgement unreachable | `extHubAcknowledgementFailed()` |

### UC-15 — Return partner item (`ReturnPartnerItemTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| Partner item overdue (extends to `UC-04`) | `extPartnerItemOverdue()` |
| ILL Hub unreachable | `extHubUnreachable()` |

### UC-16 — Lend copy to partner (`LendCopyToPartnerTest`)

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| Requested copy is unavailable | `extCopyUnavailable()` |
| Requested copy is reserved for a campus Member | `extCopyReservedForMember()` |

## 6. Additional planned test coverage

| Test class | Coverage |
|---|---|
| `BorrowBookTest` | Allow borrowing at exactly 10.00 outstanding fine when all other conditions are satisfied; reject borrowing above 10.00. |
| `ReserveBookTest` | Reserve unavailable books, send reservation-ready notifications, and expire holds after three days using a fixed clock. |
| `SearchCatalogueTest` | Allow anonymous catalogue searches without authentication. |
| `ViewAccountTest` | Display current loans, reservations and fines only to authenticated members. |
| `ManageCatalogueTest` | Add titles and copies, update details and withdraw damaged copies. |
| `ExtendLoanTest` | Extend a loan and record the reason. |
| `WaiveFineTest` | Waive a fine and record the reason. |
| `DueDateReminderTest` | Send reminders two days before the due date using a fixed clock. |
| `AuthenticateTest` | Accept valid university cards through the University IdP, reject invalid cards and verify that passwords are never stored. |
| `RequestPurchaseTest` | Allow authenticated Staff to suggest titles, subject to scope confirmation (`OQ-01`). |

## 7. Open questions for the product owner and consortium

| ID | Question | Owner | Status |
|---|---|---|---|
| OQ-01 | Should `UC-12 Request purchase` be formally added to the system requirements following the additional director interview? | Library Director | Open |
| OQ-02 | Does the library officially support cash payments at the desk, or must all payments use CampusPay? | Head Librarian & Finance | Open |
| OQ-03 | What consortium SLA, maximum loan duration, and inter-library overdue fee apply when partner items are kept late? | Consortium Coordinator | Open |
| OQ-04 | May Students escalate an unavailable ILL title to `UC-12 Request purchase`, or is escalation restricted to Staff? | Library Director & Head Librarian | Open |

## 8. Conclusion

All requirements `R1`–`R14` are mapped across `UC-01`–`UC-16`. All 16 use cases have tagged JUnit 6 skeleton test classes in `src/test/java/edu/itc/library/usecases/` with intentional `fail("not implemented")` method bodies (covering every specified scenario in `UC-01`, `UC-02`, `UC-04`, and `UC-13`, plus baseline scenarios for the remaining 12 use cases).

All diagrams (`context.puml`, `library-v1.puml`, `library-v2.puml`, `library-final.puml`, `ill.puml`, `packages.puml`) pass `plantuml.jar -checkonly` and render cleanly to PNG via `-Playout=smetana`.
