package edu.itc.shop.service;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import edu.itc.shop.domain.Money;

@DisplayName("PricingService")
class PricingServiceTest {

    private static TaxTable taxTable;
    private PricingService pricingService;

    @BeforeAll
    static void loadTaxTable() {
        taxTable = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(taxTable);
    }

    @AfterEach
    void tearDown() {
        pricingService = null;
    }

    @Test
    @DisplayName("calculates gross amount and breakdown for DE")
    void calculatesGrossForGermany() {
        Money net = Money.of("10.00");

        Money gross = pricingService.gross(net, "DE");
        List<PriceLine> lines = pricingService.breakdown(net, "DE");

        assertAll("gross",
            () -> assertEquals(new BigDecimal("11.90"), gross.amount()),
            () -> assertEquals(Money.EUR, gross.currency()),
            () -> assertEquals(3, lines.size())
        );
    }

    @Test
    @DisplayName("builds itemized price breakdown for FR")
    void buildsBreakdownForFrance() {
        List<PriceLine> lines = pricingService.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
            .extracting(PriceLine::label, PriceLine::amount)
            .containsExactly(
                tuple("net", Money.of("100.00")),
                tuple("VAT 20 %", Money.of("20.00")),
                tuple("gross", Money.of("120.00"))
            );
    }

    @Nested
    @DisplayName("when country is unknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("gross() throws exception mentioning country code")
        void grossRejectsUnknownCountry() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.gross(Money.of("10.00"), "XX")
            );

            assertTrue(exception.getMessage().contains("XX"));
        }

        @Test
        @DisplayName("breakdown() throws exception mentioning country code")
        void breakdownRejectsUnknownCountry() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.breakdown(Money.of("10.00"), "XX")
            );

            assertTrue(exception.getMessage().contains("XX"));
        }
    }
}