package edu.itc.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private Long loanId;
    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(Long loanId, LocalDate borrowedOn,
                LocalDate dueOn, LocalDate returnedOn) {
        this.loanId = loanId;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public boolean isOverdue(LocalDate today) {
        return today.isAfter(dueOn);
    }

    public int daysLate(LocalDate today) {
        if (!isOverdue(today)) {
            return 0;
        }

        return Math.toIntExact(
            ChronoUnit.DAYS.between(dueOn, today)
        );
    }

    public Long getLoanId() {
        return loanId;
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
