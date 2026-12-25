package edu.itc.library.domain;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public record Money(BigDecimal amount, String currency) {

    public Money {
        if (amount == null || currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Invalid money value");
        }
    }

    public Money multiply(int multiplier) {
        return new Money(
            amount.multiply(BigDecimal.valueOf(multiplier)),
            currency
        );
    }

    public Money min(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }

        return amount.compareTo(other.amount) <= 0 ? this : other;
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }
}