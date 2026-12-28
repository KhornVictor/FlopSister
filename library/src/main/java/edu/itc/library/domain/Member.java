package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Member {

    @Id
    private UUID id;

    private String name;

    @Embedded
    @AttributeOverride(
        name = "value",
        column = @Column(name = "email")
    )
    private Email email;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private ContactPreference contactPreference = ContactPreference.EMAIL;

    @OneToMany(mappedBy = "member")
    private List<Loan> loans = new ArrayList<>();

    @OneToMany(mappedBy = "member")
    private List<Fine> fines = new ArrayList<>();

    protected Member() {
        // Required by JPA
    }

    protected Member(UUID id, String name, Email email) {
        this(id, name, email, null);
    }

    protected Member(UUID id, String name,
                     Email email, String phoneNumber) {
        this(id, name, email, phoneNumber, ContactPreference.EMAIL);
    }

    protected Member(UUID id, String name,
                     Email email, String phoneNumber,
                     ContactPreference contactPreference) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.contactPreference = contactPreference == null
            ? ContactPreference.EMAIL
            : contactPreference;
    }

    public abstract int maxLoans();

    public abstract int loanPeriodDays();

    public List<Loan> activeLoans() {
        return loans.stream()
            .filter(loan -> loan.returnedOn() == null)
            .toList();
    }

    public List<Fine> openFines() {
        return fines.stream()
            .filter(fine -> !fine.isPaid())
            .toList();
    }

    public boolean canBorrow() {
        return activeLoans().size() < maxLoans();
    }

    public boolean canBorrow(int currentLoans) {
        return currentLoans < maxLoans();
    }

    public BorrowResult borrow(Copy copy, LocalDate today) {

        if (!canBorrow()) {
            return new Rejected(
                "loan limit " + maxLoans() + " reached"
            );
        }

        if (copy.status() != CopyStatus.AVAILABLE) {
            return new Rejected("copy not available");
        }

        Loan loan = new Loan(
            UUID.randomUUID(),
            this,
            copy,
            today,
            today.plusDays(loanPeriodDays())
        );

        copy.markOnLoan();
        loans.add(loan);

        return new Borrowed(loan);
    }

    public UUID getMemberId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email.value();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public ContactPreference contactPreference() {
        return contactPreference == null
            ? ContactPreference.EMAIL
            : contactPreference;
    }
}