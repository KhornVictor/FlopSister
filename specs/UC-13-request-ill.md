# USE CASE UC-13 — Request inter-library loan

**Scope:** Campus Library System — Inter-library loans subsystem (system use case)

**Level:** User goal

**Primary actor:** Member (Student or Staff)

**Supporting actors:** Partner library (via ILL Hub), University IdP (via `UC-11`), Mail relay

**Goal:** Allow an authenticated Member to request a title the campus library does not own from a consortium partner library through the ILL Hub API.

**Stakeholders and interests:**
- **Member:** Wants timely access to titles missing from ITC's catalogue and clear status updates.
- **Consortium / Partner library:** Wants valid, deduplicated requests containing accurate bibliographic identifiers.
- **Librarian:** Wants incoming ILL requests tracked cleanly for receipt (`UC-14`) and return (`UC-15`).
- **Library Director (offstage):** Wants expanded collection access through the consortium without buying every rare title.

**Preconditions:**
1. The Member holds an active university card.
2. The Campus Library System is available.
3. The requested title is not currently available in ITC's own catalogue (verified via `UC-05`).
4. The University IdP is configured to authenticate Members.

**Minimal guarantee:**
- No false partner loan confirmation is issued if submission fails.
- If the ILL Hub is unreachable, the request is persisted safely in `PENDING_RETRY` without losing member input.
- No university password is stored by the Campus Library System.

**Success guarantee:**
- An ILL request record is created with status `REQUESTED` and linked to the authenticated Member.
- The request is forwarded to the consortium ILL Hub API with a correlation ID.
- The Member receives confirmation containing the request ID and expected consortium response window.

**Trigger:** Member selects a title absent from ITC's catalogue and requests an inter-library loan.

## Main success scenario

1. Member presents their university card and requests a title not owned by ITC.
2. System authenticates the Member through the University IdP (`UC-11 Authenticate`).
3. Member supplies the bibliographic details (ISBN or title/author) and confirms submission.
4. System queries the consortium ILL Hub API to confirm at least one partner library holds an available copy.
5. System forwards the lending request to the selected partner library via the ILL Hub API and records the correlation ID.
6. System stores the ILL request with status `REQUESTED` and confirms submission to the Member.

## Extensions

**2a. University IdP rejects the university card**

- 2a1. System receives an authentication failure from the University IdP.
- 2a2. System informs the Member that authentication failed.
- 2a3. The use case fails. No ILL request is created or forwarded.

**3a. Title is not available in the consortium (R11)**

- 3a1. The ILL Hub reports that no partner library owns an available copy of the requested title.
- 3a2. System records the outcome as `UNAVAILABLE` and notifies the Member via the Mail relay (R8).
- 3a3. If the Member is Staff (Student eligibility pending `OQ-04`), System offers escalation to `UC-12 Request purchase`.
- 3a4. The use case ends without forwarding a partner loan request.

**5a. ILL Hub is unreachable (R11)**

- 5a1. System cannot reach the ILL Hub API or times out while forwarding the request.
- 5a2. System saves the request locally with status `PENDING_RETRY` and queues it for automatic retry.
- 5a3. System informs the Member that the request was accepted and is queued pending consortium connectivity.
- 5a4. The use case ends in a queued state; once connectivity returns, the system forwards the request and updates the status to `REQUESTED`.

## Special requirements

- Requests to the ILL Hub API must use authenticated consortium credentials (API key/OAuth), distinct from `UC-11`.
- Retried requests must carry an idempotency key so partner libraries never receive duplicate loans.
- Timeout thresholds must prevent kiosk or web sessions from hanging when the ILL Hub is slow.

## Business rules

- **R8:** Notification e-mails are dispatched via the university Mail relay.
- **R10:** Every action requiring member identity authenticates through the University IdP. The library never stores passwords.
- **R11:** Authenticated Members may request titles not owned by ITC via the consortium ILL Hub API; unavailable titles notify the Member, and unreachable Hub submissions are queued for retry.

## Open issues

1. May Students escalate an unavailable title to `UC-12 Request purchase`, or only Staff? (Tracked as `OQ-04`.)
2. Should Members with outstanding fines above 10.00 (R4) also be blocked from placing ILL requests? (Align with `OQ-03`.)
3. What is the retry schedule and expiration window for `PENDING_RETRY` requests?
