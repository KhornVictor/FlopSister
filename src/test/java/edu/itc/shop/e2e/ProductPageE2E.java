package edu.itc.shop.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

import edu.itc.shop.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static edu.itc.shop.testing.ProductBuilder.aProduct;

/**
 * End-to-end browser test for the public product page ({@code /products/KB-01}).
 * Excluded from the default build; run with {@code ./mvnw test -Dgroups=e2e}
 * (or pass {@code -Dshop.url=http://localhost:8080} to target an already running server).
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProductPageE2E {

    @LocalServerPort
    int port;

    @Autowired
    ProductRepository products;

    @BeforeEach
    void seedProductWhenRunningLocally() {
        String externalUrl = System.getProperty("shop.url");
        if ((externalUrl == null || externalUrl.isBlank()) && products.findBySku("KB-01").isEmpty()) {
            products.save(aProduct()
                    .withSku("KB-01")
                    .withName("Mechanical Keyboard")
                    .withPriceCents(4990)
                    .withStock(5)
                    .build());
        }
    }

    @Test
    void productPageShowsDetailsAndIncrementsCartCounter() {
        String externalUrl = System.getProperty("shop.url");
        String baseUrl = (externalUrl != null && !externalUrl.isBlank())
                ? externalUrl.replaceAll("/+$", "")
                : "http://localhost:" + port;

        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true))) {
            Page page = browser.newPage();
            page.navigate(baseUrl + "/products/KB-01");

            Locator heading = page.getByRole(AriaRole.HEADING,
                    new Page.GetByRoleOptions().setName("Mechanical Keyboard"));
            Locator price = page.getByTestId("price");
            Locator cartCount = page.getByTestId("cart-count");
            Locator addToCart = page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Add to cart"));

            assertThat(heading).isVisible();
            assertThat(price).hasText("49,90 €");
            assertThat(cartCount).hasText("0");

            addToCart.click();

            assertThat(cartCount).hasText("1");
        }
    }
}
