package edu.itc.shop.regression;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.service.PricingService;
import edu.itc.shop.service.TaxTable;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Bug103DiscountRegressionTest {

    private final PricingService pricing = new PricingService(TaxTable.load("eu-2026"));

    /**
     * Bug #103: "A 33 % discount on 10.00 shows 6.69 in the cart but 6.70 on the invoice."
     * Reported by support; PricingService.discounted used RoundingMode.HALF_EVEN instead of HALF_UP
     * used by Money.percentOff. (33 % off 10.00 is exact 6.70; 33 % off 1.50 is 1.005, where
     * HALF_EVEN yields 1.00 while HALF_UP yields 1.01, exposing the mismatch directly.)
     */
    @Test
    void bug103_discountUsesHalfUpRoundingLikeMoney() {
        Money net = Money.of("1.50");
        Percent discount = Percent.of(33);

        Money invoice = net.percentOff(discount);
        Money cart = pricing.discounted(net, discount);

        assertThat(cart).isEqualTo(invoice).isEqualTo(Money.of("1.01"));
    }
}
