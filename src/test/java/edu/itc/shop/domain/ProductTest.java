package edu.itc.shop.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void allowsZeroPriceAndRejectsNegativePrice() {
        Product free = new Product("FREE-01", "Sticker", 0);
        assertThat(free.priceCents()).isZero();

        assertThatThrownBy(() -> new Product("FREE-02", "Sticker", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }
}
