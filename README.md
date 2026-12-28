# Lab8 - Class Diagram

## Task 1 – Domain Model from the Use Cases - Victor

### 1. Domain Model Diagram

![Task 1 Domain Model Diagram](diagrams/task1-domain.png)

Mermaid source: [task1-domain.mmd](diagrams/task1-domain.mmd)

### 2. Noun Extraction Table

| Noun | Decision | Reason |
|---|---|---|
| Book | class | Core bibliographic entry searched in UC-02, reserved in UC-05, and managed in UC-08. |
| Copy | class | Individual physical copy with its own barcode, shelf, and status; separate from Book (UC-02, UC-03, UC-08). |
| Member | class | Registered borrower whose record is created in UC-01 and referenced by loans, reservations, and fines. |
| Loan | class | Tracks each borrowing transaction, due date, return date, and overdue check (UC-03, UC-04, UC-07). |
| Reservation | class | Queued hold placed by a member when no copy of a book is available (UC-04, UC-05). |
| Fine | class | Monetary penalty issued for an overdue loan and paid by a member (UC-03, UC-04, UC-06). |
| Librarian | class | Staff actor who registers members, issues/returns loans, and manages the catalogue (UC-01, UC-03, UC-04, UC-08). |
| Money | class | Value object (`<<record>>`) pairing a numeric amount with its currency for fines (UC-04, UC-06). |
| Isbn | class | Value object (`<<record>>`) representing a validated book identifier (UC-02, UC-08). |
| Email | class | Value object (`<<record>>`) representing a member's or librarian's validated e-mail address (UC-01, UC-07). |
| CopyStatus | class | Enumeration (`<<enumeration>>`) of copy states: `AVAILABLE`, `ON_LOAN`, `RESERVED`, `LOST`, `WITHDRAWN` (UC-02, UC-03, UC-08). |
| ReservationStatus | class | Enumeration (`<<enumeration>>`) of reservation states: `WAITING`, `NOTIFIED`, `FULFILLED`, `CANCELLED` (UC-04, UC-05). |
| Title | attribute of Book | Descriptive text used to identify and search books (UC-02, UC-08). |
| Author | attribute of Book | Stored as `authors: List<String>` for search by author (UC-02). |
| Published year | attribute of Book | Simple integer metadata describing when a book was published. |
| Barcode | attribute of Copy | Unique string identifier scanned during checkout (UC-03). |
| Shelf | attribute of Copy | Location string displayed in search results and updated by librarians (UC-02, UC-08). |
| Due date | attribute of Loan | Stored as `dueOn: LocalDate` to determine overdue loans (UC-03, UC-04, UC-07). |
| Student | attribute of Member | Represented by `memberType` in Task 1; becomes a subclass of `Member` in Task 3 (UC-01, UC-03). |
| Staff | attribute of Member | Represented by `memberType` in Task 1; becomes a subclass of `Member` in Task 3 (UC-01, UC-03). |
| Catalogue | discard | Represents the collection of all `Book` instances rather than a standalone domain object (UC-02, UC-08). |
| Notice | discard | Transient e-mail or SMS message that is sent rather than persisted as a domain record (UC-01, UC-07). |
| Fee policy | discard | Calculation rule rather than stored data; modeled as an abstract `FeePolicy` strategy in Task 3 (UC-04). |
| Payment gateway | discard | External payment service, not a stored domain entity; modeled as an interface in Task 3 (UC-06). |
| Card | discard | Payment instrument token passed to the external payment gateway, never stored in the domain (UC-06). |
| Member card | discard | Physical token carrying the member's identifier used when scanning at checkout (UC-03). |
| Loan limit | discard | Derived business rule depending on member type (5 for students, 10 for staff), introduced polymorphically in Task 3 (UC-03). |
| Preference | discard | Delivery preference not persisted in the Task 1 snapshot; modeled as `ContactPreference` in Task 3 (UC-07). |

### 3. Optional Attributes

- `Loan.returnedOn: LocalDate [0..1]` — `null` while the copy is still out on loan; populated when returned in UC-04.
- `Member.phoneNumber: String [0..1]` — optional contact number used when notifying a member by SMS in UC-07.

### 4. What Was Discarded and Why

`Catalogue` was discarded because it simply denotes the set of all books already represented by `Book`, rather than an entity with its own lifecycle or attributes. `Notice` was discarded because welcome and overdue notifications are transient outbound messages that are sent and not stored as domain records. External or transient payment and rule concepts—`Payment gateway`, `Card`, `Member card`, and `Fee policy`—were excluded from the analysis-level data model because payment credentials are never persisted and policies and external integrations belong to the behavioral hierarchy introduced in Task 3.

---

## Task 2 – Associations, Multiplicity and Navigability - Meylorng

### 1. Book / Copy

| Question | Answer |
| --- | --- |
| Can the part exist without the whole? | No |
| Is the part shared? | No |
| Who creates the part? | Book |
| Does deletion cascade? | Yes |
| Decision | Composition |

**Justification:**

Book and Copy use composition because each copy belongs to a particular book. The book manages its copies, and deleting the book also deletes its copies.

### 2. Member / Loan

| Question | Answer |
| --- | --- |
| Can the part exist without the whole? | Yes, as a historical loan record |
| Is the part shared? | No |
| Who creates the part? | The library system through the librarian |
| Does deletion cascade? | No |
| Decision | Plain association |

**Justification:**

Member and Loan use a plain association because a loan is a separate transaction record. Historical loan records should be retained even if a member is no longer active.

## Task 3 – Generalization and Interfaces - Mengseang

### 1. Member: Abstract Class

`Member` is an abstract class because Student and Staff share common attributes such as memberId, name, email, and phoneNumber. It also provides shared behavior through the `canBorrow()` method. However, each subclass implements its own `maxLoans()` and `loanPeriodDays()` methods.

An abstract class is appropriate because it allows code reuse and represents a common base for different member types.

### 2. NotificationChannel: Interface

`NotificationChannel` is an interface because EmailChannel and SmsChannel provide different implementations of the same notification behavior. Both classes must implement `send()` and `supports()`.

An interface is appropriate because it defines a common contract without requiring the implementing classes to share a parent class or implementation.

---

## Task 4 – Package Architecture and Java/JPA Implementation - Samnang

**Implemented by:** Hour Samnang

### 1. Package Architecture

The library application is organized into five packages:

| Package | Responsibility |
| --- | --- |
| `web` | REST controllers and data transfer objects |
| `service` | Application use cases and transaction coordination |
| `domain` | Entities, value objects, business rules and repository interfaces |
| `repository` | Spring Data JPA repository adapters |
| `infrastructure` | Email, SMS and payment gateway implementations |

The domain package does not depend on the other application packages. The service layer depends on domain abstractions rather than concrete repository implementations.

The repository and infrastructure packages extend or implement interfaces defined in the domain layer. This follows the Dependency Inversion Principle.

### 2. Package Diagram

![Task 4 Package Diagram](diagrams/task4-packages.png)

Mermaid source: [task4-packages.mmd](diagrams/task4-packages.mmd)

### 3. UML-to-Java/JPA Translation Table

| UML element | Java construct | JPA annotation or mapping |
| --- | --- | --- |
| Abstract Member class | `abstract class Member` | `@Entity`, `@Inheritance(strategy = InheritanceType.JOINED)` |
| Student specialization | `class Student extends Member` | `@Entity` |
| Staff specialization | `class Staff extends Member` | `@Entity` |
| Member identifier | `UUID id` | `@Id` |
| Book–Copy composition | `List<Copy> copies` | `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)` |
| Book–Copy ownership | Foreign key stored in Copy | `@JoinColumn(name = "book_isbn", nullable = false)` |
| Member–Loan association | `List<Loan> loans` | `@OneToMany(mappedBy = "member")` |
| Loan–Member association | `Member member` | `@ManyToOne(optional = false)` |
| Loan–Copy association | `Copy copy` | `@ManyToOne(optional = false)` |
| Money value object | `record Money` | `@Embeddable`, `@Embedded` |
| Email value object | `record Email` | `@Embeddable`, `@Embedded`, `@AttributeOverride` |
| CopyStatus enumeration | `enum CopyStatus` | `@Enumerated(EnumType.STRING)` |
| Fine–Loan association | `Loan loan` | `@OneToOne(optional = false)`, unique foreign key |
| Sealed BorrowResult | `sealed interface` with Borrowed and Rejected records | Not persisted |
| LoanRepository interface | Domain interface extended by JpaLoanRepository | Spring Data `JpaRepository` and `@Query` |

### 4. JPA Implementation Deviations

JPA introduces implementation requirements that are not necessarily represented in the conceptual UML model.

- Entity classes are non-final and provide protected no-argument constructors for JPA.
- Member and Loan use UUID identifiers, following the Task 4 starter implementation.
- Book uses a String ISBN as its primary key. The Isbn record is retained as a domain value object.
- Member and Loan use a plain association without cascade deletion or orphan removal to preserve historical loan records.
- Email uses an attribute override to map its value to the email database column.
- Member stores all loans and uses `activeLoans()` to return only loans that have not been returned.
- The legacy Loan constructor is retained for compatibility with the existing fee policy unit tests. Loans created using this constructor are not intended for persistence.

### 5. Borrowing Business Rules

The borrowing operation is implemented in `Member.borrow(Copy copy, LocalDate today)`.

| Rule | Student | Staff |
| --- | --- | --- |
| Maximum active loans | 5 | 10 |
| Loan duration | 14 days | 30 days |

The operation checks the member's active loan count and the availability of the requested copy.

If borrowing succeeds, a new Loan is created, the due date is calculated, the copy status becomes ON_LOAN, and the loan is added to the member's collection.

The operation returns either:

- `Borrowed(Loan loan)` for successful borrowing.
- `Rejected(String reason)` for unsuccessful borrowing.

The sealed interface allows exhaustive pattern matching using Java switch expressions.

### 6. Repository Abstraction

The domain defines the LoanRepository, MemberRepository and CopyRepository interfaces.

The repository package provides Spring Data JPA adapters:

- JpaLoanRepository
- JpaMemberRepository
- JpaCopyRepository

JpaLoanRepository implements an overdue-loan query that selects loans whose due date has passed and whose return date is null.

LoanService uses the domain repository interfaces to retrieve members and copies and persist successful borrowing operations within a transaction.

### 7. Unit Test Results

The following four plain JUnit tests were implemented in MemberLoanLimitTest:

| Test | Expected result | Status |
| --- | --- | --- |
| studentCannotExceedFiveLoans | Sixth student loan is rejected | PASS |
| staffMayHoldTenLoans | Ten staff loans are accepted and the eleventh is rejected | PASS |
| studentDueDateIsFourteenDays | Student due date is fourteen days after borrowing | PASS |
| copyOnLoanIsRejected | An unavailable copy cannot be borrowed again | PASS |

The staff test also verifies the thirty-day loan period.

Full Maven test results:

- Tests run: 9
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS

Test evidence: [task4-tests.txt](library/evidence/task4-tests.txt)

### 8. H2 Database Verification

The application was started using:

```bash
mvn -q spring-boot:run
```

Hibernate successfully initialized the H2 database and generated ten entity or collection tables.

The generated SQL confirmed the following relationships:

| Table | Foreign key | Referenced table |
| --- | --- | --- |
| student | id | member |
| staff | id | member |
| copy | book_isbn | book |
| loan | member_id | member |
| loan | copy_barcode | copy |
| reservation | book_isbn | book |
| reservation | member_id | member |
| fine | loan_id | loan |
| fine | member_id | member |

The separate Member, Student and Staff tables confirm the JOINED inheritance strategy.

The non-null book_isbn foreign key in Copy confirms the ownership mapping between Book and Copy. The composition lifecycle is configured through cascade and orphan removal annotations.

Spring Boot started successfully on port 8080.

Startup evidence: [task4-h2-startup.txt](library/evidence/task4-h2-startup.txt)

### 9. Implementation Scope and Limitations

The implementation focuses on the package architecture, JPA mappings, repository abstractions and borrowing rules required by Task 4.

The following features remain outside the completed implementation:

- Automatic reservation queue management and enforcement of the three-reservation limit.
- Enforcement of the minimum of one copy per book.
- Automatic fine issuance and borrowing rejection based on unpaid fines.
- The Loan–Librarian issuer association.
- Full member registration endpoints.
- End-to-end API, concurrent borrowing and cascade deletion integration tests.

These limitations distinguish the implemented Task 4 requirements from the broader conceptual library system.

### 10. Conclusion

Task 4 demonstrates the translation of UML class diagrams into Java classes, records, interfaces and JPA mappings.

The implementation separates domain logic from application services and persistence adapters, applies JOINED inheritance, models composition and associations, and uses a sealed interface to represent borrowing outcomes.

All nine tests passed, and the Spring Boot application successfully initialized the H2 database.

---

## Task 5 – SOLID Review of LibraryManager - Boramey

### 1. Before Refactoring

The legacy `LibraryManager` combines borrowing, returning, fine calculation, payment, notifications, catalogue export, reporting and member registration.

It directly depends on five concrete technology classes:

- `JdbcTemplate`
- `JavaMailSender`
- `TwilioClient`
- `StripeClient`
- `PdfWriter`

![Task 5 Before Diagram](diagrams/task5-before.png)

Mermaid source: [task5-before.mmd](diagrams/task5-before.mmd)

**Operation count note:** The assignment requests nine operations, but the supplied `LibraryManager` code explicitly declares eight methods. This diagram includes all eight supplied methods rather than inventing a ninth.

### 2. SOLID Violations and Design Smells

| # | Principle | Smell in LibraryManager | Explanation |
| --- | --- | --- | --- |
| 1 | SRP | God class with many responsibilities | Borrowing, returning, fines, payments, notifications, exports, reports and registration are handled by one class. |
| 2 | OCP | Member type string conditionals | Adding another member type requires changing the STUDENT/STAFF conditional logic. |
| 3 | LSP | Member behavior is not polymorphic | Different member types are selected using strings instead of substitutable Member subtypes. |
| 4 | DIP | Direct dependency on StripeClient | Fine payment depends on a concrete payment provider rather than a PaymentGateway abstraction. |
| 5 | DIP | Direct dependency on communication technologies | The class directly uses JavaMailSender and TwilioClient instead of NotificationChannel. |
| 6 | SRP | SQL mixed with application logic | The class contains database queries and updates alongside business rules and use-case coordination. |
| 7 | SRP | Export and report generation mixed with business logic | CSV file handling and PDF generation are responsibilities unrelated to borrowing or fine calculation. |
| 8 | OCP | Notification preference conditional | Adding another notification channel requires modifying the SMS-versus-email conditional. |
| 9 | DIP | Concrete PDF writer dependency | Monthly reporting depends directly on PdfWriter instead of a report-writing abstraction. |

### 3. After Refactoring

The replacement design separates application services, domain abstractions, repository adapters and infrastructure adapters.

![Task 5 After Diagram](diagrams/task5-after.png)

Mermaid source: [task5-after.mmd](diagrams/task5-after.mmd)

The five application services have focused responsibilities:

| Service | Responsibility |
| --- | --- |
| LoanService | Coordinate borrowing and loan operations |
| FineService | Assess and pay fines |
| NotificationService | Select and send notifications |
| CatalogueService | Handle catalogue export operations |
| ReportService | Coordinate monthly report generation |

The domain defines abstractions such as LoanRepository, MemberRepository, FeePolicy, NotificationChannel, PaymentGateway and ReportWriter.

Infrastructure and repository adapters implement these abstractions. Services do not directly depend on concrete infrastructure classes.

### 4. Refactoring Decision Table

| # | Change | Principle | Before | After |
| --- | --- | --- | --- | --- |
| 1 | Split LibraryManager into five services | SRP | One class with eight supplied methods and five technology dependencies | LoanService, FineService, NotificationService, CatalogueService and ReportService |
| 2 | Replace member type conditionals with polymorphism | OCP, LSP | STUDENT/STAFF string comparisons for limits and periods | Member.maxLoans() and Member.loanPeriodDays() overridden by Student and Staff |
| 3 | Introduce repository abstractions | DIP | LibraryManager executes SQL directly through JdbcTemplate | Services depend on LoanRepository, MemberRepository and CopyRepository |
| 4 | Abstract notification channels | OCP, DIP | Direct mail/SMS dependencies and an SMS preference conditional | NotificationChannel implemented by EmailChannel and SmsChannel |
| 5 | Abstract payment processing | DIP | Direct StripeClient dependency | FineService depends on PaymentGateway, implemented by StripePaymentGateway |
| 6 | Extract fine calculation policy | SRP, OCP, DIP | Fine calculation rules are embedded in LibraryManager | FineService delegates assessment to FeePolicy; DailyFeePolicy supplies the default rules |
| 7 | Separate report generation | SRP, DIP | Monthly report generation directly uses PdfWriter | ReportService depends on ReportWriter, implemented by PdfReportWriter |
| 8 | Separate catalogue export | SRP | CSV file I/O and catalogue SQL are handled inside LibraryManager | CatalogueService handles the catalogue use case through domain abstractions |

### 5. Implemented Refactoring: FineService and FeePolicy

The original `computeFine(String loanId, LocalDate today)` method combines database access and fine calculation.

The refactored implementation uses:

```java
public Money assess(Loan loan, LocalDate today) {
    return feePolicy.compute(loan, today);
}
```

`FineService` receives a `FeePolicy` through constructor injection. It does not calculate late days, choose a daily rate or apply a maximum fine itself.

`LibraryConfig` configures `DailyFeePolicy` as the default Spring bean using `@Bean`.

The default policy uses:

| Rule | Value |
| --- | ---: |
| Daily fine | USD 0.50 |
| Maximum fine | USD 20.00 |
| Currency | USD |

### 6. FineService Unit Tests

`FineServiceTest` verifies the delegation behavior without starting a Spring application context.

| Test | Purpose | Expected result |
| --- | --- | --- |
| assessDelegatesToPolicy | Uses a fake FeePolicy that returns a predetermined amount | Service returns exactly the policy's amount |
| onTimeLoanProducesNoFine | Assesses a loan that is not overdue | Zero fine |

Run the focused test:

```bash
mvn -q -f library/pom.xml test -Dtest=FineServiceTest
```

Expected result:

- Tests run: 2
- Failures: 0
- Errors: 0
- Skipped: 0

### 7. SOLID Design Outcome

The refactored design improves separation of responsibilities and reduces coupling to concrete technologies.

- SRP: Application services have focused responsibilities.
- OCP: New member types and notification channels can be added through polymorphism and implementations of existing abstractions.
- LSP: Student and Staff provide their own member-specific behavior through the Member contract.
- ISP: NotificationChannel and PaymentGateway expose focused contracts for their respective responsibilities.
- DIP: Services depend on domain abstractions instead of concrete infrastructure implementations.

The after diagram represents the proposed architecture. The FineService delegation and its two unit tests are implemented and verified. The remaining services and adapters in the diagram describe the intended design and are not all implemented by this Task 5 refactoring.

---

## Challenge – Reverse-Engineer, Reconcile, Decide - Victor

### 1. As-Is Prototype Class Diagram

The prototype inventory contains 15 concrete/abstract classes across five packages (`web`, `service`, `domain`, `repository`, `infrastructure`) plus four domain repository interfaces (`LoanRepository`, `MemberRepository`, `CopyRepository`, `FineRepository`) — 19 core classifiers — together with the referenced types (`BorrowRequest`, `LoanDto`, `NotificationChannel`, `FeePolicy`, `BorrowResult`, `CopyStatus`) and external dependencies (`JavaMailSender`, `StripeClient`, `Clock`).

![Challenge As-Is Diagram](diagrams/challenge-asis.png)

Mermaid source: [challenge-asis.mmd](diagrams/challenge-asis.mmd)

### 2. Discrepancy Table (As-Is Prototype vs. Task 3–5 Design)

| # | Area | As-Is Prototype (`challenge-asis.mmd`) | Task 3–5 Design | Reconciled Decision (`challenge-design.mmd`) |
| --- | --- | --- | --- | --- |
| 1 | `Member.email` | Raw `String email` | Validated `@Embeddable` `Email` record | Keep `Email` `@Embeddable` record inside `Member` (validated, self-documenting) |
| 2 | `Book` – `Copy` mapping | Bidirectional (`@OneToMany(mappedBy="book")` + `@ManyToOne Book book`) | Unidirectional composition (`@OneToMany(cascade=ALL, orphanRemoval=true) @JoinColumn(name="book_isbn", nullable=false)`) | **ADR-0001**: Keep unidirectional composition; remove `Book` back-reference from `Copy` |
| 3 | `LoanService` dependencies | 6 fields (`LoanRepository`, `CopyRepository`, `MemberRepository`, `Clock`, `FeePolicy`, `JavaMailSender`) | 3–4 fields, all in `domain`, no concrete technology | Keep exactly 4 fields (`LoanRepository`, `MemberRepository`, `CopyRepository`, `NotificationChannel`), all in `domain`; pass `LocalDate today` explicitly instead of holding `Clock` |
| 4 | Notifications and `EmailChannel` | `MemberService` and `LoanService` depend directly on `JavaMailSender`; `EmailChannel` implements `NotificationChannel` but nothing injects it | `NotificationChannel` in `domain`, realized by `EmailChannel` and `SmsChannel` | **ADR-0002**: Register `EmailChannel` and `SmsChannel` beans in `LibraryConfig`; inject `List<NotificationChannel>` into `MemberService`, `LoanService`, and `NotificationService`; remove `JavaMailSender` from all services |
| 5 | `FineService` payment dependency | Depends directly on concrete `StripeClient` | `PaymentGateway` interface in `domain`, realized by `StripePaymentGateway` | Inject `FineRepository`, `FeePolicy`, and `PaymentGateway` (3 domain ports); keep `StripeClient` out of `service` |
| 6 | Member `kind` discriminator | `RegisterMemberRequest` and `MemberDto` use raw `String kind` | Polymorphic `Student` and `Staff` subclasses in `domain` | Replace raw `String kind` with typed `MemberKind` enum in `web` DTOs; `MemberController` maps DTOs to `Student` / `Staff` so `domain` and `service` remain free of discriminators |
| 7 | Missing entities and repositories | `Fine` and `Reservation` entities are missing even though `FineService.pay()` returns `Fine` and holds `FineRepository` | Both `Fine` and `Reservation` entities exist in `domain` | Include `Fine`, `Reservation`, `FineRepository`, `ReservationRepository`, `JpaFineRepository`, and `JpaReservationRepository` |
| 8 | Domain attributes and sealed result | `Copy` omits `shelf` and state methods; `Member` omits `phoneNumber`, `contactPreference`, `fines`, `canBorrow()`; `LoanService.borrow()` returns `Loan` | Full domain attributes plus sealed `BorrowResult` (`Borrowed`, `Rejected`) | Keep `BorrowResult`, `Money`, `Email`, `Copy.shelf`, `Student.programme`, `Member.phoneNumber`, `Member.contactPreference`, `Member.fines`, and `Loan.markReturned()` |
| 9 | Identifier type for `Fine` | Prototype signature assumes `UUID fineId` | Existing `library/` schema uses `Long fineId` with `IDENTITY` generation | Keep `Long fineId` on `Fine` and `FineRepository` to stay compatible with the existing H2 schema verified in Task 4 |
| 10 | Service and web layer completeness | Prototype specifies `MemberController`, `MemberService`, `LoanService.giveBack()`, and `FineService.pay()` | `MemberController` was a stub; `MemberService`, `giveBack()`, and `pay()` were absent | Implement `MemberService`, `MemberController` (`POST /api/members`, `GET /api/members/{id}`), `LoanService.giveBack()` (`POST /api/loans/{loanId}/return`), and `FineService.pay()` while keeping `POST /api/loans/borrow` compatible |

### 3. Reconciled Design Class Diagram

Every fix in the reconciled diagram traces to a row in the discrepancy table above. Every association leaving `service` ends in `domain`, `LoanService` holds exactly 4 associations, and `Book`–`Copy` remains a unidirectional composition.

![Challenge Design Diagram](diagrams/challenge-design.png)

Mermaid source: [challenge-design.mmd](diagrams/challenge-design.mmd)

### 4. Architecture Decision Records

#### ADR-0001: Keep Book–Copy composition unidirectional

Status: accepted | Date: 2026-12-28

##### Context

UC-02 and UC-08 manage copies through their owning `Book`, and `Book` owns the lifecycle of its copies (`cascade = ALL`, `orphanRemoval = true`). The faculty prototype mapped `Book`–`Copy` bidirectionally (`@OneToMany(mappedBy = "book")` plus `@ManyToOne Book book`), whereas the Task 2–4 domain model maps it one-way from `Book` to `Copy` with `@JoinColumn(name = "book_isbn", nullable = false)`.

##### Decision

We map the `Book`–`Copy` composition unidirectionally from `Book` to `Copy` using `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)` and `@JoinColumn(name = "book_isbn", nullable = false)`, with no `Book` field on `Copy`.

##### Alternatives

- **Bidirectional `@OneToMany(mappedBy = "book")` + `@ManyToOne Book book`:** Rejected because no use case navigates from a `Copy` back to its `Book` via the Java object graph, and bidirectional associations require keeping both ends synchronized in memory, introduce accidental circular references during serialization, and expose the owning aggregate root from a child entity.
- **Unidirectional `@ManyToOne Book book` on `Copy` only:** Rejected because it breaks the composition semantics in `Book.addCopy(...)` and prevents cascade deletion and orphan removal from being owned by `Book`.

##### Consequences

- **Easier:** Composition invariants stay encapsulated inside `Book` (`addCopy` creates the `Copy`, and `copies()` returns an unmodifiable `List.copyOf(copies)` snapshot); `Copy` stays small, cohesive, and free of cyclic references.
- **Harder:** Queries that need the `Book` for a given `barcode` (for example in a future search/return view) must look up the owning `Book` through a repository query joining on `book_isbn`.
- **What we must watch:** With `@OneToMany @JoinColumn`, Hibernate issues an extra `UPDATE` when adding a `Copy` if the FK is managed solely from the parent side; we also must keep `nullable = false` on `book_isbn` so orphan copies cannot exist in the database.

#### ADR-0002: Route all notifications through NotificationChannel

Status: accepted | Date: 2026-12-28

##### Context

UC-01 (welcome message) and UC-07 (scheduled overdue notices) send messages over email or SMS according to a member's `ContactPreference`. In the prototype, both `MemberService` and `LoanService` inject `JavaMailSender` directly while `EmailChannel` already implements `NotificationChannel` in `infrastructure` with nothing using it. Direct technology imports in `service` violate DIP and OCP and block unit testing without mail infrastructure.

##### Decision

We route all member notifications exclusively through the domain `NotificationChannel` interface, wire `EmailChannel` and `SmsChannel` as Spring beans in `LibraryConfig`, and remove `JavaMailSender` from all classes in `service`.

##### Alternatives

- **Keep `JavaMailSender` injected directly in `MemberService` and `LoanService`:** Rejected because it couples application services to Spring Mail, leaves SMS support requiring conditional branches in every service, and wastes the existing `NotificationChannel` abstraction.
- **Introduce a single `NotificationService` injected into `MemberService` and `LoanService`:** Rejected for this layer boundary because it would create `service`-to-`service` arrows, violating the package rule that every arrow leaving a service ends in `domain`.

##### Consequences

- **Easier:** Adding a new delivery mechanism (e.g., push notifications or Slack) requires only a new `NotificationChannel` implementation and bean registration; unit tests verify notifications with lightweight in-memory fakes and zero Spring context.
- **Harder:** Services that emit notifications (`MemberService`, `LoanService`, `NotificationService`) each receive `List<NotificationChannel>` and dispatch by `supports(preference)`, which adds a small helper loop in each service.
- **What we must watch:** At least one `NotificationChannel` bean must exist for each supported `ContactPreference`; otherwise messages for that preference would be silently skipped unless guarded by a startup check or fallback channel.

### 5. Code Implementation and Verification

The two ADRs and reconciled design are implemented in `library/`:

- `domain`: Added `FineRepository` and `ReservationRepository`; added `findById(UUID)` to `LoanRepository`; added `contactPreference` to `Member` (with overloaded constructors on `Member`, `Student`, and `Staff`); added `Copy.markAvailable()`, `Loan.markReturned(LocalDate)`, and `Fine` accessors (`fineId()`, `loan()`, `issuedOn()`). `Book`–`Copy` remains unidirectional composition (ADR-0001).
- `repository`: Added `JpaFineRepository` and `JpaReservationRepository`.
- `config`: Registered `EmailChannel` and `SmsChannel` as `NotificationChannel` beans in `LibraryConfig` (ADR-0002).
- `service`: Added `MemberService`; updated `LoanService` to hold `LoanRepository`, `MemberRepository`, `CopyRepository`, and `List<NotificationChannel>` (4 domain dependencies) and implemented `giveBack(UUID, LocalDate)`; updated `FineService` with `FineRepository` and `pay(Long, String)` while preserving the 2-arg constructor for Task 5 compatibility; annotated `NotificationService` with `@Service`.
- `web`: Added `MemberKind`, `RegisterMemberRequest`, `MemberDto`, and `LoanDto`; wired `MemberController` (`POST /api/members`, `GET /api/members/{id}`) and added `POST /api/loans/{loanId}/return` on `LoanController`.
- `test`: Added `ChallengeAdrTest` verifying unidirectional `Book`–`Copy` mapping, `NotificationChannel` routing on `MemberService` and `LoanService`, `FineService.pay(...)`, and the service dependency rules.

Verification results:

- Mermaid rendering: `diagrams/challenge-asis.png` and `diagrams/challenge-design.png` rendered cleanly with `@mermaid-js/mermaid-cli`.
- `mvn -f library/pom.xml verify`: `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` (`MemberLoanLimitTest` 4, `FeePolicyTest` 4, `LibraryApplicationTests` 1, `ChallengeAdrTest` 5, `FineServiceTest` 2) — `BUILD SUCCESS`.
