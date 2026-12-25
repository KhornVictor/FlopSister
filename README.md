## Task 2 – Associations, Multiplicity and Navigability

### 1. Book / Copy

| Question | Answer |
|---|---|
| Can the part exist without the whole? | No |
| Is the part shared? | No |
| Who creates the part? | Book |
| Does deletion cascade? | Yes |
| Decision | Composition |

**Justification:**

Book and Copy use composition because each copy belongs to a particular book. The book manages its copies, and deleting the book also deletes its copies.

### 2. Member / Loan

| Question | Answer |
|---|---|
| Can the part exist without the whole? | Yes, as a historical loan record |
| Is the part shared? | No |
| Who creates the part? | The library system through the librarian |
| Does deletion cascade? | No |
| Decision | Plain association |

**Justification:**

Member and Loan use a plain association because a loan is a separate transaction record. Historical loan records should be retained even if a member is no longer active.
## Task 3 – Generalization and Interfaces

### 1. Member: Abstract Class

`Member` is an abstract class because Student and Staff share common attributes such as memberId, name, email, and phoneNumber. It also provides shared behavior through the `canBorrow()` method. However, each subclass implements its own `maxLoans()` and `loanPeriodDays()` methods.

An abstract class is appropriate because it allows code reuse and represents a common base for different member types.

### 2. NotificationChannel: Interface

`NotificationChannel` is an interface because EmailChannel and SmsChannel provide different implementations of the same notification behavior. Both classes must implement `send()` and `supports()`.

An interface is appropriate because it defines a common contract without requiring the implementing classes to share a parent class or implementation.

---

## Task 4 – Package Architecture and Java/JPA Implementation

**Implemented by:** Hour Samnang

### 1. Package Architecture

The library application is organized into five packages:

| Package | Responsibility |
|---|---|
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
|---|---|---|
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
|---|---|---|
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
|---|---|---|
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
|---|---|---|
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