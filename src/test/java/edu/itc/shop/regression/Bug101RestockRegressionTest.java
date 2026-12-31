package edu.itc.shop.regression;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.InsufficientStockException;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.ProductService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Bug101RestockRegressionTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    private ProductService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-09-25T10:00:00Z"), ZoneOffset.UTC);
        service = new ProductService(repo, prices, clock);
    }

    /**
     * Bug #101: "Restocking with a negative delta larger than the stock leaves the stock negative."
     * Reported by support; ProductService.restock checked {@code beforeLastUnit < 0} instead of
     * rejecting {@code stock + delta < 0}.
     */
    @Test
    void bug101_restockBelowZeroIsRejectedAndStockIsUnchanged() {
        Product product = aProduct().withStock(5).build();
        when(repo.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.restock(1L, -6))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Product 1 has 5 in stock, cannot remove 6");

        assertThat(product.stock()).isEqualTo(5);
        verify(repo, never()).save(any());
    }
}
