
# Task 5 — Traceability Matrix

## 1. Requirement-to-use-case matrix

Scope: Campus Library System

- `x`: Requirement covered by a use case.
- `x(na)`: Requirement covered by a specific extension.
- Empty cell: No direct relationship.

| Req | UC01 | UC02 | UC03 | UC04 | UC05 | UC06 | UC07 | UC08 | UC09 | UC10 | UC11 | UC12 | Test class (JUnit 6) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| R1 | x | | | | | | | | | | x | | BorrowBookTest, AuthenticateTest |
| R2 | | x | | | | | | | | | | | ReturnBookTest |
| R3 | x(6a) | | x | | | | | | | | | | BorrowBookTest, ReserveBookTest |
| R4 | x(4a) | x(6a) | | x | | | | | x | | | | BorrowBookTest, ReturnBookTest, PayFineTest, WaiveFineTest |
| R5 | | | | x | | | | | | | | | PayFineTest |
| R6 | | | | | | | x | | | | | | ManageCatalogueTest |
| R7 | | | | | | | | x | x | | | | ExtendLoanTest, WaiveFineTest |
| R8 | | x(6a) | x | | | | | | | x | | | ReturnBookTest, ReserveBookTest, DueDateReminderTest |
| R9 | | | | | x | x | | | | | | | SearchCatalogueTest, ViewAccountTest |
| R10 | x | x | x | x | | x | | | | | x | x | AuthenticateTest and authenticated use-case tests |

## 2. Traceability findings

### Forward traceability (R → UC)

| ID | Finding | Resolution | Status |
|---|---|---|---|
| F01 | R8 requires a fine-issued email, but the original UC-02 extension 6a did not explicitly send one. | Added a fine-issued email notification step to extension 6a, updated the corresponding Gherkin scenario, and associated the Mail relay with UC-02 in the final diagram. | Resolved |
| F02 | R3 requires reservation-ready notifications and a three-day reservation hold. | Both behaviors are mapped to UC-03 and included in the planned ReserveBookTest coverage. | Addressed in design and test plan |
| F03 | R10 requires authentication for actions needing member identity, but the original UC-12 did not include UC-11. | Added the authentication include relationship from UC-12 to UC-11 in the final diagram. | Resolved |
| F04 | R8 requires reminders two days before the due date. | Retained UC-10, added the time stereotype to its triggering actor, and planned deterministic tests using an injected `java.time.Clock` and `Clock.fixed(...)`. | Addressed in design and test plan |
| F05 | R7 requires recording a reason for loan extensions and fine waivers. | Included reason-recording checks in ExtendLoanTest and WaiveFineTest. | Addressed in test plan |

### Backward traceability (UC → R)

| ID | Finding | Resolution | Status |
|---|---|---|---|
| B01 | UC-12 Request purchase is not directly requested by R1–R10. | Retained it because Task 3 introduces it through an additional director interview. Recorded OQ-01 for formal scope confirmation. | Open — OQ-01 |
| B02 | UC-04 extension 3a introduces cash payment at the library desk, which is not specified by R5. | Recorded OQ-02. Cash payment remains provisional until the policy is confirmed. | Open — OQ-02 |
| B03 | The original diagram associated the Mail relay with UC-04, but the payment specification does not explicitly require an email. | Removed the unsupported association from the final diagram and associated the Mail relay with UC-02 for fine-issued notifications. | Resolved |

### Use-case-to-test traceability (UC → Test)

Every use case has a planned JUnit 6 test class. The three fully specified use cases have individual test methods for their main success scenarios and extensions.

Time-dependent tests will use an injected `java.time.Clock` and `Clock.fixed(...)` to produce deterministic results.

No use case is missing a planned test class. Tests involving unconfirmed requirements remain provisional until the corresponding open questions are resolved.

## 3. Planned JUnit 6 test classes

| Use case | Name | Test class |
|---|---|---|
| UC-01 | Borrow book | BorrowBookTest |
| UC-02 | Return book | ReturnBookTest |
| UC-03 | Reserve book | ReserveBookTest |
| UC-04 | Pay fine | PayFineTest |
| UC-05 | Search catalogue | SearchCatalogueTest |
| UC-06 | View my account | ViewAccountTest |
| UC-07 | Manage catalogue | ManageCatalogueTest |
| UC-08 | Extend loan | ExtendLoanTest |
| UC-09 | Waive fine | WaiveFineTest |
| UC-10 | Send due-date reminders | DueDateReminderTest |
| UC-11 | Authenticate | AuthenticateTest |
| UC-12 | Request purchase | RequestPurchaseTest |

## 4. Scenario test methods

### UC-01 — Borrow book

Test class: `BorrowBookTest`

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 4a — Outstanding fine exceeds 10.00 | `ext4aFineAboveLimit()` |
| 6a — Copy is reserved for another Member | `ext6aCopyReserved()` |
| 6b — Copy is not available | `ext6bCopyUnavailable()` |

### UC-02 — Return book

Test class: `ReturnBookTest`

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 4a — No active loan is found | `ext4aNoActiveLoan()` |
| 5a — Member reports that the copy is damaged | `ext5aDamagedCopy()` |
| 6a — Book is returned late | `ext6aLateReturn()` |

The late-return test must verify that the loan is closed, the fine is calculated at 0.50 per day, a fine-issued email is queued through the university Mail relay, and the return succeeds even if the fine remains unpaid.

### UC-04 — Pay fine

Test class: `PayFineTest`

| Scenario | Test method |
|---|---|
| Main success scenario | `mainSuccessScenario()` |
| 2a — University IdP rejects the university card | `ext2aCardRejected()` |
| 4a — CampusPay is unreachable | `ext4aCampusPayUnreachable()` |
| 5a — CampusPay declines the payment | `ext5aPaymentDeclined()` |
| 3a — Member chooses to pay at the library desk | `ext3aCashPayment()` |

The cash-payment test is provisional and depends on the resolution of OQ-02.

## 5. Additional planned test coverage

| Test class | Coverage |
|---|---|
| BorrowBookTest | Allow borrowing at exactly 10.00 outstanding fine when all other conditions are satisfied; reject borrowing above 10.00. |
| ReserveBookTest | Reserve unavailable books, send reservation-ready notifications, and expire holds after three days using a fixed clock. |
| SearchCatalogueTest | Allow anonymous catalogue searches without authentication. |
| ViewAccountTest | Display current loans, reservations and fines only to authenticated members. |
| ManageCatalogueTest | Add titles and copies, update details and withdraw damaged copies. |
| ExtendLoanTest | Extend a loan and record the reason. |
| WaiveFineTest | Waive a fine and record the reason. |
| DueDateReminderTest | Send reminders two days before the due date using a fixed clock. |
| AuthenticateTest | Accept valid university cards through the University IdP, reject invalid cards and verify that passwords are never stored. |
| RequestPurchaseTest | Allow authenticated Staff to suggest titles, subject to scope confirmation. |

## 6. Open questions for the product owner

| ID | Question | Status |
|---|---|---|
| OQ-01 | Should UC-12 Request purchase be formally added to the system requirements following the additional director interview? | Open |
| OQ-02 | Does the library officially support cash payments at the desk, or must all payments use CampusPay? | Open |

## 7. Conclusion

All requirements R1–R10 are mapped to the relevant use cases. All 12 use cases have planned JUnit 6 test classes, and all 15 scenarios from UC-01, UC-02 and UC-04 have corresponding test methods.

The following corrections were completed during Task 5:

- Added the missing fine-issued email notification to UC-02 and its corresponding Gherkin scenario.
- Added the Mail relay association to UC-02.
- Added the authentication include relationship from UC-12 to UC-11.
- Removed the unsupported Mail relay association from UC-04.
- Added visible use case identifiers from UC-01 to UC-12.
- Added the time stereotype to the scheduled reminder actor.
- Improved primary and supporting actor placement.
- Improved the overall readability of the final use case diagram.

The remaining policy and scope questions are documented as OQ-01 and OQ-02 for the product owner.

The final use case diagram contains 12 use cases and passes PlantUML syntax validation with exit code 0. The final PNG has been successfully generated and visually reviewed.

All requirements have traceability mappings, and identified findings have been addressed through design corrections, planned test coverage, or documented open questions.

The JUnit 6 test classes and methods are planned deliverables and have not been implemented or executed.
