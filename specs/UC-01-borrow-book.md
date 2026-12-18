# USE CASE UC-01 — Borrow book

**Scope:** Campus Library System (system use case)

**Level:** User goal

**Primary actor:** Member (Student or Staff)

**Goal:** Allow a member to borrow an available library book using their university card.

**Stakeholders and interests:**
- **Member:** Wants to borrow an available book quickly and know its due date.
- **Library:** Wants accurate loan records and correct book availability.
- **Librarian:** Wants borrowing rules to be enforced consistently.
- **Library Director (offstage):** Wants efficient self-service borrowing and reliable library operations.

**Preconditions:**
1. The member has an active university card.
2. The selected book copy exists in the library catalogue.
3. The library circulation service is available.
4. The University IdP is configured to authenticate members.

**Minimal guarantee:**
- No loan is created if the borrowing process fails.
- The book copy's existing status remains unchanged if borrowing is unsuccessful.
- No university password is stored by the Campus Library System.

**Success guarantee:**
- A loan record is created and associated with the member and book copy.
- A due date is assigned to the loan.
- The book copy is marked as `ON_LOAN`.
- The member receives confirmation of the loan and its due date.

**Trigger:** Member presents their university card and requests to borrow a selected book copy at a desk terminal or self-service kiosk.

## Main success scenario

1. Member presents their university card.
2. System authenticates the Member through the University IdP (UC-11 Authenticate).
3. Member requests to borrow a selected book copy.
4. System checks the Member's outstanding fine amount.
5. Member identifies the selected book copy.
6. System verifies that the copy is available and not reserved for another Member.
7. Member confirms the borrowing request.
8. System creates the loan record, assigns the due date according to the library loan policy, marks the copy as `ON_LOAN`, and confirms the loan to the Member.

## Extensions

**2a. University IdP rejects the university card**

- 2a1. System receives an authentication failure from the University IdP.
- 2a2. System informs the Member that authentication failed.
- 2a3. The use case fails. No loan is created.

**4a. Outstanding fine exceeds 10.00 (R4)**

- 4a1. System detects that the Member's outstanding fine is greater than 10.00.
- 4a2. System informs the Member that borrowing is blocked because of the outstanding fine.
- 4a3. The use case fails. No loan is created and the copy remains available.

**6a. Copy is reserved for another Member (R3)**

- 6a1. System detects that the selected copy is reserved for another Member.
- 6a2. System informs the Member that the copy cannot be borrowed.
- 6a3. The use case fails. No loan is created and the reservation remains unchanged.

**6b. Copy is not available**

- 6b1. System detects that the selected copy is already on loan or withdrawn.
- 6b2. System informs the Member that the copy cannot currently be borrowed.
- 6b3. The use case fails. No loan is created.

## Special requirements

- The borrowing process should respond promptly at both desk terminals and self-service kiosks.
- The system must protect member identity and personal information.
- The system must support accessible self-service interactions.
- Authentication must use the University IdP through the configured identity provider integration.

## Business rules

- **R1:** Students and staff borrow books using their university cards.
- **R3:** A reserved book is held for the requesting Member for 3 days.
- **R4:** Late returns incur a fine of 0.50 per day. Members with outstanding fines above 10.00 cannot borrow.
- **R10:** Every action requiring member identity must authenticate through the University IdP. The library never stores passwords.

## Open issues

1. What is the official borrowing period for each type of Member? A 28-day loan period is used as a provisional assumption for the lab example.
2. What is the maximum number of books a Member can borrow simultaneously?
3. Can a Member renew an existing loan, and under what conditions?
4. What happens when the University IdP is temporarily unavailable?