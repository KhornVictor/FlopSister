package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
public class Loan {

    @Id
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(optional = false)
    @JoinColumn(name = "copy_barcode", nullable = false)
    private Copy copy;

    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    protected Loan() {
        // Required by JPA
    }

    public Loan(UUID id, Member member, Copy copy,
                LocalDate borrowedOn, LocalDate dueOn) {

        this.id = id;
        this.member = member;
        this.copy = copy;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    // Compatibility constructor for existing FeePolicyTest
    public Loan(Long loanId, LocalDate borrowedOn,
                LocalDate dueOn, LocalDate returnedOn) {

        this.id = new UUID(0L, loanId);
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public boolean isOverdue(LocalDate today) {
        LocalDate end = returnedOn == null
            ? today : returnedOn;

        return end.isAfter(dueOn);
    }

    public int daysLate(LocalDate today) {
        LocalDate end = returnedOn == null
            ? today : returnedOn;

        if (!isOverdue(today)) {
            return 0;
        }

        return Math.toIntExact(
            ChronoUnit.DAYS.between(dueOn, end)
        );
    }

    public void markReturned(LocalDate returnedOn) {
        if (returnedOn == null) {
            throw new IllegalArgumentException("Return date is required");
        }
        if (this.returnedOn != null) {
            throw new IllegalStateException("Loan is already returned");
        }
        this.returnedOn = returnedOn;
    }

    public UUID getLoanId() {
        return id;
    }

    public Member member() {
        return member;
    }

    public Copy copy() {
        return copy;
    }

    public LocalDate borrowedOn() {
        return borrowedOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    public LocalDate returnedOn() {
        return returnedOn;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }
}