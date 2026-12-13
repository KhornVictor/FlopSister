package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

// tests the domain logic without Spring
@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money money = Money.of("10.00");

        assertAll("money scale",
            () -> assertEquals(2, money.amount().scale()),
            () -> assertEquals(
                new BigDecimal("10.00"),
                money.amount()
            )
        );
    }

    @Test
    @DisplayName("plus() adds two amounts")
    void plusAddsAmounts() {
        Money first = Money.of("10.00");
        Money second = Money.of("5.00");

        Money result = first.plus(second);

        assertEquals(
            new BigDecimal("15.00"),
            result.amount()
        );
    }

    @Test
    @DisplayName("times() multiplies an amount")
    void timesMultipliesAmount() {
        Money money = Money.of("10.00");

        Money result = money.times(3);

        assertEquals(
            new BigDecimal("30.00"),
            result.amount()
        );
    }

    @Test
    @DisplayName("negative amounts are rejected")
    void negativeAmountIsRejected() {
        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("-1.00")
            );

        assertTrue(
            exception.getMessage().contains("negative")
        );
    }

    @Test
    @DisplayName("adding different currencies is rejected")
    void addingDifferentCurrenciesIsRejected() {
        Money euros = Money.of("10.00");
        Money dollars = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> euros.plus(dollars)
        );

        assertTrue(exception.getMessage().contains("currencies differ"));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("uses half-up rounding")
        void roundsHalfUp() {
            Money money = Money.of("10.005");

            assertEquals(
                new BigDecimal("10.01"),
                money.amount()
            );
        }

        @Test
        @DisplayName("calculates percentage discount")
        void calculatesPercentageDiscount() {
            Money original = Money.of("100.00");

            Money discounted =
                original.percentOff(Percent.of(15));

            assertEquals(
                new BigDecimal("85.00"),
                discounted.amount()
            );
        }
    }
}