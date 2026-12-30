
package edu.itc.shop.service;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.OrderStatus;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;

class PricingRulesParamTest {

    private static PricingService pricingService;

    @BeforeAll
    static void setUp() {
        pricingService = new PricingService(TaxTable.load("eu-2026"));
    }

    // 1. VAT rate for each country
    @ParameterizedTest(name = "[{index}] {0} → {1} %")
    @CsvSource({
        "DE, 19",
        "FR, 20",
        "IE, 23",
        "'', 0"
    })
    void vatRatePerCountry(String country, int expectedRate) {
        assertEquals(expectedRate, TaxTable.load("eu-2026").rateFor(country));
    }

    // 2. Gross prices from a CSV file
    @ParameterizedTest
    @CsvFileSource(
        resources = "/fixtures/tax-rates.csv",
        numLinesToSkip = 1
    )
    void grossFromCsvFile(String net, String country, String gross) {
        Money actual = pricingService.gross(Money.of(net), country);

        assertEquals(Money.of(gross), actual);
    }

    // 3. Discount cases from a MethodSource
    static Stream<Arguments> discountCases() {
        return Stream.of(
            Arguments.of(Money.of("100.00"), Percent.of(0), Money.of("100.00")),
            Arguments.of(Money.of("100.00"), Percent.of(15), Money.of("85.00")),
            Arguments.of(Money.of("0.01"), Percent.of(50), Money.of("0.01")),
            Arguments.of(Money.of("100.00"), Percent.of(100), Money.of("0.00")),
            Arguments.of(Money.of("10.00"), Percent.of(33), Money.of("6.70")),
            Arguments.of(Money.ZERO, Percent.of(50), Money.ZERO)
        );
    }

    @ParameterizedTest
    @MethodSource("discountCases")
    void discountIsApplied(Money net, Percent off, Money expected) {
        assertEquals(expected, pricingService.discounted(net, off));
    }

    // 4. Blank SKU validation
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankSkuIsRejected(String sku) {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Product(sku, "Name", 100)
        );
    }

    // 5. Closed order statuses are not editable
    @ParameterizedTest
    @EnumSource(
        value = OrderStatus.class,
        names = {"PAID", "SHIPPED", "CANCELLED"}
    )
    void closedStatusesAreNotEditable(OrderStatus status) {
        assertFalse(status.isEditable());
    }

    // 6. Remaining order statuses are editable
    @ParameterizedTest
    @EnumSource(
        value = OrderStatus.class,
        mode = EnumSource.Mode.EXCLUDE,
        names = {"PAID", "SHIPPED", "CANCELLED"}
    )
    void openStatusesAreEditable(OrderStatus status) {
        assertTrue(status.isEditable());
    }
}
