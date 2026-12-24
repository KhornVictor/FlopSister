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
