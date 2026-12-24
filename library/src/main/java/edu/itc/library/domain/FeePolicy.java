package edu.itc.library.domain;

import java.time.LocalDate;

public abstract class FeePolicy {

    private final String currency;

    protected FeePolicy(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Invalid currency");
        }
        this.currency = currency;
    }

    public final Money compute(Loan loan, LocalDate today) {
        if (loan == null || today == null) {
            throw new IllegalArgumentException("Loan and date are required");
        }

        int daysLate = loan.daysLate(today);

        if (daysLate == 0) {
            return Money.zero(currency);
        }

        return fee(daysLate).min(cap());
    }

    protected abstract Money fee(int daysLate);

    protected abstract Money cap();
}
