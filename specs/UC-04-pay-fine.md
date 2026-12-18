# USE CASE UC-04 — Pay fine

**Scope:** Campus Library System (system use case)

**Level:** User goal

**Primary actor:** Member (Student or Staff)

**Supporting actors:** CampusPay, Librarian (for payment at the library desk, subject to confirmation of the cash-payment policy)

**Goal:** Allow a Member to pay an outstanding library fine and have their account updated.

**Stakeholders and interests:**
- **Member:** Wants to pay an outstanding fine securely and receive confirmation.
- **Library:** Wants accurate fine balances and payment records.
- **CampusPay:** Wants valid payment requests and reliable transaction processing.
- **Librarian:** Wants to record and verify payments made at the library desk.
- **Library Director (offstage):** Wants reliable fine collection, accurate financial records, and accountability.

**Preconditions:**
1. The Member has an active university card.
2. The Member has at least one outstanding library fine.
3. The Campus Library System is available.
4. CampusPay is configured for online payments.

**Minimal guarantee:**
- The outstanding fine is not incorrectly marked as paid.
- No payment is recorded as successful without verified payment confirmation.
- The Member's outstanding balance remains accurate if payment fails.
- Payment information is handled securely.

**Success guarantee:**
- The payment is successfully confirmed.
- The payment transaction is recorded against the Member's account.
- The corresponding fine is marked as `PAID`.
- The Member's outstanding fine balance is updated.
- The Member receives payment confirmation.

**Trigger:** Member selects an outstanding library fine and requests to pay it. This may happen directly or after UC-02 Return book identifies an overdue fine.

## Main success scenario

1. Member requests to pay an outstanding library fine.
2. System authenticates the Member through the University IdP (UC-11 Authenticate).
3. Member selects the outstanding fine and chooses online payment through CampusPay.
4. System sends a payment request with the fine amount to CampusPay.
5. Member reviews and authorizes the payment through CampusPay.
6. System receives and verifies successful payment confirmation from CampusPay, records the payment, marks the fine as `PAID`, and updates the Member's outstanding balance.
7. Member receives payment confirmation.

## Extensions

**2a. University IdP rejects the university card**

- 2a1. System receives an authentication failure from the University IdP.
- 2a2. System informs the Member that authentication failed.
- 2a3. The use case fails. No payment is initiated, and the fine remains outstanding.

**4a. CampusPay is unreachable**

- 4a1. System cannot connect to CampusPay or does not receive a response.
- 4a2. System informs the Member that the payment status cannot currently be confirmed.
- 4a3. System checks the transaction status with CampusPay when communication becomes available.
- 4a4. If CampusPay confirms that payment was not completed, the fine remains outstanding. The Member may retry from step 3 or end the use case without changing the fine status.
- 4a5. If CampusPay confirms that payment was successful, the System continues at step 6 to record the payment and update the Member's account.

**5a. CampusPay declines the payment**

- 5a1. CampusPay rejects the payment request.
- 5a2. System receives the declined-payment response.
- 5a3. System informs the Member that the payment was declined.
- 5a4. No successful payment is recorded, and the fine remains outstanding.
- 5a5. The Member may retry from step 3. If the Member cancels, the use case ends without changing the fine status.

**3a. Member chooses to pay at the library desk (pending policy confirmation)**

- 3a1. Member requests to pay the outstanding fine in cash at the library desk.
- 3a2. Librarian receives the cash and verifies the amount.
- 3a3. System records the payment made by the Librarian.
- 3a4. System marks the fine as `PAID` and updates the Member's outstanding balance.
- 3a5. Member receives payment confirmation. The use case ends successfully.

## Special requirements

- Online payment must use a secure connection to CampusPay.
- Payment confirmation must be verified before updating the fine status.
- The system must prevent duplicate payment records for the same transaction.
- Payment records must include the transaction reference, amount, date, and time.
- Member identity and payment information must be protected.
- The payment process should respond promptly and clearly communicate failures.

## Business rules

- **R4:** Overdue fines are calculated at 0.50 per day. Members with outstanding fines above 10.00 cannot borrow books.
- **R5:** Online fine payments are processed through CampusPay.
- **R10:** Every action requiring Member identity must authenticate through the University IdP. The library never stores passwords.

## Open issues

1. Does the library officially support cash payments at the library desk, or must all payments use CampusPay?
2. What happens if CampusPay confirms a payment but the Campus Library System does not receive the response?
3. Can a Member make partial payments?
4. How should the system handle duplicate payment notifications from CampusPay?
5. Should the system automatically retry a failed or interrupted payment request?