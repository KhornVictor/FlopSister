package edu.itc.shop.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaxTableTest {

    @Test
    void loadsTableNameAndRates() {
        TaxTable table = TaxTable.load("eu-2026");

        assertThat(table.name()).isEqualTo("eu-2026");
        assertThat(table.rates())
                .containsEntry("DE", 19)
                .containsEntry("FR", 20)
                .containsEntry("IE", 23);
    }

    @Test
    void rejectsUnknownTableName() {
        assertThatThrownBy(() -> TaxTable.load("missing-table"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("missing-table");
    }

    @Test
    void rejectsNullCountryCode() {
        TaxTable table = TaxTable.load("eu-2026");

        assertThatThrownBy(() -> table.rateFor(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }
}
