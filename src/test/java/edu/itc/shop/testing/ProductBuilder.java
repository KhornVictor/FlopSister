package edu.itc.shop.testing;

import java.util.UUID;

import edu.itc.shop.domain.Product;

/**
 * Builder for creating Product objects in tests.
 */
public class ProductBuilder {

    private String sku = "TEST-" + UUID.randomUUID();
    private String name = "Test Product";
    private int priceCents = 4990;
    private int stock = 10;

    private ProductBuilder() {
    }

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public Product build() {
        return new Product(sku, name, priceCents, stock);
    }
}
