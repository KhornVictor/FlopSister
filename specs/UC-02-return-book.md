# USE CASE UC-02 — Return book

**Scope:** Campus Library System (system use case)

**Level:** User goal

**Primary actor:** Member (Student or Staff)

**Goal:** Allow a Member to return a borrowed book copy and have the loan record closed.

**Stakeholders and interests:**
- **Member:** Wants the returned book to be recorded correctly and their account updated.
- **Library:** Wants accurate loan records and correct book availability.
- **Librarian:** Wants returned and damaged copies to be identified correctly.
- **Library Director (offstage):** Wants efficient return operations and reliable circulation records.

**Preconditions:**
1. The Member has an active university card.
2. The book copy is recorded in the library catalogue.
3. The Member has an active loan for the returned copy.
4. The circulation service is available.

**Minimal guarantee:**
- The existing loan record is not incorrectly deleted.
- If the return process fails, the loan remains open.
- Any reported damage is recorded without incorrectly marking the copy as available.

**Success guarantee:**
- The active loan is closed.
- The return date and time are recorded.
- The copy status is updated according to its condition.
- Any applicable overdue fine is calculated and recorded.
- The Member receives return confirmation and any fine information.

**Trigger:** Member presents their university card and the borrowed book copy for return at the library desk or self-service return point.

## Main success scenario

1. Member presents their university card and the borrowed book copy.
2. System authenticates the Member through the University IdP (UC-11 Authenticate).
3. Member requests to return the identified book copy.
4. System locates the active loan associated with the Member and copy.
5. Member confirms that the identified copy is the one being returned.
6. System closes the loan, records the return date and time, and updates the copy status.
7. Member receives confirmation that the book has been returned.
8. System informs the Member of any overdue fine already recorded and provides the outstanding amount.

## Extensions

**2a. University IdP rejects the university card**

- 2a1. System receives an authentication failure from the University IdP.
- 2a2. System informs the Member that authentication failed.
- 2a3. The use case fails. The loan remains open and no return is recorded.

**4a. No active loan is found for the Member and copy**

- 4a1. System cannot find an active loan matching the Member and book copy.
- 4a2. System informs the Member that the copy cannot be returned against their account.
- 4a3. The use case fails. No loan record is changed.

**5a. Member reports that the copy is damaged**
- 5a1. Member reports damage to the returned copy.
- 5a2. System records the damage report.
- 5a3. System marks the copy as `DAMAGED` or `QUARANTINED` instead of `AVAILABLE`.
- 5a4. System continues at step 6, closing the loan, recording the return date and time, and keeping the copy marked as `DAMAGED` or `QUARANTINED`.

**6a. Book is returned late (R4, R8)**

- 6a1. System detects that the return date is later than the loan due date.
- 6a2. System calculates the overdue fine at 0.50 per day.
- 6a3. System records the fine against the Member's account.
- 6a4. System queues a fine-issued email notification through the university Mail relay (R8).
- 6a5. System offers the Member the option to pay the fine through UC-04 Pay fine.
- 6a6. The return process rejoins step 7. The loan remains closed even if the fine is unpaid.

## Special requirements

- The return process should respond promptly.
- The system must protect member identity and personal information.
- The return date and time must be recorded accurately.
- Damaged copies must not be made available for borrowing until they are checked.

## Business rules

- **R2:** Returning a book closes the loan immediately.
- **R4:** Late returns incur a fine of 0.50 per day. Members with outstanding fines above 10.00 cannot borrow.
- **R8:** The system sends fine-issued email notifications through the university Mail relay.
- **R10:** Every action requiring member identity must authenticate through the University IdP. The library never stores passwords.

## Open issues

1. How are damaged copies inspected and approved before becoming available again?
2. Is there a grace period for overdue returns?
3. How should the system calculate partial days overdue?
4. Should a return be allowed when the University IdP is temporarily unavailable?