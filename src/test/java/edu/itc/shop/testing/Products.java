package edu.itc.shop.testing;

import edu.itc.shop.domain.Product;

/**
 * Object Mother providing common Product test objects.
 */
public final class Products {

    private Products() {
    }

    public static Product keyboard() {
        return ProductBuilder.aProduct()
                .withSku("KB-01")
                .withName("Keyboard")
                .withPriceCents(4990)
                .withStock(10)
                .build();
    }

    public static Product soldOutMouse() {
        return ProductBuilder.aProduct()
                .withSku("MS-01")
                .withName("Mouse")
                .withPriceCents(1990)
                .withStock(0)
                .build();
    }
}
