package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.testing.ProductBuilder;
import edu.itc.shop.testing.Products;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    @Captor
    ArgumentCaptor<Product> savedProduct;

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-09-25T10:00:00Z"),
            ZoneOffset.UTC);

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, clock);
    }

    @Test
    void createFetchesThePriceThenSavesTheProduct() {
        when(prices.currentPrice("KB-01"))
                .thenReturn(Money.of("49.90"));

        when(repo.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateProduct request = new CreateProduct("KB-01", "Keyboard");

        ProductDto result = service.create(request);

        verify(repo).save(savedProduct.capture());

        Product captured = savedProduct.getValue();

        assertThat(result.sku()).isEqualTo("KB-01");
        assertThat(result.priceCents()).isEqualTo(4990);
        assertThat(captured.sku()).isEqualTo("KB-01");
        assertThat(captured.priceCents()).isEqualTo(4990);
        assertThat(captured.createdAt()).isEqualTo(clock.instant());

        InOrder order = inOrder(prices, repo);
        order.verify(prices).currentPrice("KB-01");
        order.verify(repo).save(any(Product.class));
    }

    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {
        when(prices.currentPrice("KB-01"))
                .thenThrow(new PriceUnavailableException("503"));

        CreateProduct request = new CreateProduct("KB-01", "Keyboard");

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessage("503");

        verify(repo, never()).save(any(Product.class));
    }

    @Test
    void getReturnsTheRequestedProduct() {
        Product keyboard = Products.keyboard();

        when(repo.findById(42L))
                .thenReturn(Optional.of(keyboard));

        ProductDto result = service.get(42L);

        assertThat(result.id()).isNull();
        assertThat(result.sku()).isEqualTo("KB-01");
        assertThat(result.name()).isEqualTo("Keyboard");

        verifyNoInteractions(prices);
    }

    @Test
    void getThrowsWhenProductDoesNotExist() {
        when(repo.findById(42L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");

        verifyNoInteractions(prices);
    }

    @Test
    void searchReturnsAllProductsWhenQueryIsBlank() {
        when(repo.findAll())
                .thenReturn(List.of(Products.keyboard()));

        List<ProductDto> results = service.search(" ");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).sku()).isEqualTo("KB-01");

        verifyNoInteractions(prices);
    }

    @Test
    void searchFindsProductsByName() {
        when(repo.findByNameContainingIgnoreCase("mouse"))
                .thenReturn(List.of(Products.soldOutMouse()));

        List<ProductDto> results = service.search("mouse");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).name()).isEqualTo("Mouse");

        verifyNoInteractions(prices);
    }

    @Test
    void restockRejectsRemovingMoreUnitsThanAvailable() {
        Product mouse = ProductBuilder.aProduct()
                .withSku("MS-02")
                .withName("Mouse")
                .withPriceCents(1990)
                .withStock(5)
                .build();

        when(repo.findById(42L))
                .thenReturn(Optional.of(mouse));

        assertThatThrownBy(() -> service.restock(42L, -10))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Product 42 has 5 in stock, cannot remove 10");

        assertThat(mouse.stock()).isEqualTo(5);
        verify(repo, never()).save(any(Product.class));
        verifyNoInteractions(prices);
    }

    @Test
    void restockAllowsRemovingAllUnitsToReachZero() {
        Product keyboard = ProductBuilder.aProduct()
                .withSku("KB-02")
                .withName("Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();

        when(repo.findById(7L)).thenReturn(Optional.of(keyboard));

        ProductDto result = service.restock(7L, -5);

        assertThat(result.stock()).isZero();
        assertThat(keyboard.stock()).isZero();
        verify(repo).save(keyboard);
        verifyNoInteractions(prices);
    }

    @Test
    void restockAddsPositiveDeltaAndSaves() {
        Product keyboard = ProductBuilder.aProduct()
                .withSku("KB-03")
                .withName("Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();

        when(repo.findById(8L)).thenReturn(Optional.of(keyboard));

        ProductDto result = service.restock(8L, 3);

        assertThat(result.stock()).isEqualTo(8);
        assertThat(keyboard.stock()).isEqualTo(8);
        verify(repo).save(keyboard);
        verifyNoInteractions(prices);
    }

    @Test
    void restockThrowsWhenProductDoesNotExist() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restock(99L, 5))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 99 not found");

        verify(repo, never()).save(any(Product.class));
        verifyNoInteractions(prices);
    }
}
