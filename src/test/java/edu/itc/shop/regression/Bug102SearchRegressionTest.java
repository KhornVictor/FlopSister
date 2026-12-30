package edu.itc.shop.regression;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.testing.Products;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Bug102SearchRegressionTest {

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
     * Bug #102: "Searching 'keyboard ' with a trailing space returns nothing, although the product exists."
     * Reported by support; ProductService.search forwarded the raw query without trimming whitespace.
     */
    @Test
    void bug102_searchTrimsTrailingWhitespace() {
        when(repo.findByNameContainingIgnoreCase(anyString()))
                .thenAnswer(invocation -> "keyboard".equals(invocation.getArgument(0))
                        ? List.of(Products.keyboard())
                        : List.of());

        List<ProductDto> result = service.search("keyboard ");

        assertThat(result)
                .extracting(ProductDto::sku)
                .containsExactly("KB-01");
        verify(repo).findByNameContainingIgnoreCase("keyboard");
    }
}
