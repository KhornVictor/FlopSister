package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fineId;

    @Embedded
    private Money amount;

    private LocalDate issuedOn;
    private boolean paid;

    @OneToOne(optional = false)
    @JoinColumn(
        name = "loan_id",
        nullable = false,
        unique = true
    )
    private Loan loan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    protected Fine() {
        // Required by JPA
    }

    public Fine(Loan loan, Money amount,
                LocalDate issuedOn) {

        this.loan = loan;
        this.member = loan.member();
        this.amount = amount;
        this.issuedOn = issuedOn;
        this.paid = false;
    }

    public void markPaid() {
        this.paid = true;
    }

    public boolean isPaid() {
        return paid;
    }

    public Money amount() {
        return amount;
    }

    public Long fineId() {
        return fineId;
    }

    public Loan loan() {
        return loan;
    }

    public LocalDate issuedOn() {
        return issuedOn;
    }
}