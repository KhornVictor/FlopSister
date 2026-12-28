package edu.itc.library.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import edu.itc.library.domain.DailyFeePolicy;
import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.Money;
import edu.itc.library.domain.PaymentGateway;
import edu.itc.library.domain.Receipt;

class FineServiceTest {

    private Money money(String amount) {
        return new Money(new BigDecimal(amount), "USD");
    }

    private PaymentGateway fakePaymentGateway() {
        return (amount, token) -> new Receipt(amount);
    }

    @Test
    void assessDelegatesToPolicy() {

        Money expected = money("3.50");

        FeePolicy fakePolicy = new FeePolicy("USD") {

            @Override
            protected Money fee(int daysLate) {
                return expected;
            }

            @Override
            protected Money cap() {
                return money("20.00");
            }
        };

        FineService service = new FineService(
            fakePolicy,
            fakePaymentGateway()
        );

        Loan loan = new Loan(
            1L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 20),
            null
        );

        Money result = service.assess(
            loan,
            LocalDate.of(2026, 12, 25)
        );

        assertEquals(expected, result);
    }

    @Test
    void onTimeLoanProducesNoFine() {

        FeePolicy policy = new DailyFeePolicy(
            "USD",
            money("0.50"),
            money("20.00")
        );

        FineService service = new FineService(
            policy,
            fakePaymentGateway()
        );

        Loan loan = new Loan(
            2L,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 30),
            null
        );

        Money result = service.assess(
            loan,
            LocalDate.of(2026, 12, 25)
        );

       assertEquals(0, result.amount().compareTo(BigDecimal.ZERO));
    }
}
