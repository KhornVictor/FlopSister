package edu.itc.library;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import edu.itc.library.domain.Loan;
import edu.itc.library.domain.Money;
import edu.itc.library.domain.DailyFeePolicy;
import edu.itc.library.domain.FlatFeePolicy;

class FeePolicyTest {

    private Money money(String amount) {
        return new Money(new BigDecimal(amount), "USD");
    }

    @Test
    void shouldReturnZeroWhenLoanIsNotOverdue() {
        Loan loan = new Loan(
            1L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 30),
            null
        );

        DailyFeePolicy policy = new DailyFeePolicy(
            "USD", money("0.50"), money("10.00")
        );

        Money result = policy.compute(
            loan, LocalDate.of(2026, 12, 25)
        );

        assertEquals(0, result.amount().compareTo(money("0.00").amount()));
    }

    @Test
    void shouldCalculateDailyFeeCorrectly() {
        Loan loan = new Loan(
            2L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 20),
            null
        );

        DailyFeePolicy policy = new DailyFeePolicy(
            "USD", money("0.50"), money("10.00")
        );

        Money result = policy.compute(
            loan, LocalDate.of(2026, 12, 24)
        );

        assertEquals(0, result.amount().compareTo(money("2.00").amount()));
    }

    @Test
    void shouldApplyMaximumFeeCap() {
        Loan loan = new Loan(
            3L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 10),
            null
        );

        DailyFeePolicy policy = new DailyFeePolicy(
            "USD", money("1.00"), money("5.00")
        );

        Money result = policy.compute(
            loan, LocalDate.of(2026, 12, 20)
        );

        assertEquals(0, result.amount().compareTo(money("5.00").amount()));
    }

    @Test
    void shouldCalculateFlatFeeForOverdueLoan() {
        Loan loan = new Loan(
            4L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 20),
            null
        );

        FlatFeePolicy policy = new FlatFeePolicy(
            "USD", money("3.00"), money("10.00")
        );

        Money result = policy.compute(
            loan, LocalDate.of(2026, 12, 24)
        );

        assertEquals(0, result.amount().compareTo(money("3.00").amount()));
    }
}
