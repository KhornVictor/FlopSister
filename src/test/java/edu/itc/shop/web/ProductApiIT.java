
package edu.itc.shop.web;

import java.net.URI;
import java.util.List;

import edu.itc.shop.domain.Money;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
@DisplayName("Product API integration tests")
class ProductApiIT {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtService jwt;

    @MockitoBean
    PriceClient priceClient;

    private HttpHeaders adminHeaders() {
        HttpHeaders headers = new HttpHeaders();

        String token = jwt.issue(
                "admin", List.of("ROLE_ADMIN"));

        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        return headers;
    }

    @Test
    @DisplayName("POST creates product and GET retrieves it")
    void createAndRetrieveProduct() {

        when(priceClient.currentPrice("IT-KB-01"))
                .thenReturn(Money.of("49.90"));

        CreateProduct request = new CreateProduct(
                "IT-KB-01", "Mechanical Keyboard");

        HttpEntity<CreateProduct> entity =
                new HttpEntity<>(request, adminHeaders());

        ResponseEntity<ProductDto> created = rest.exchange(
                "/api/products",
                HttpMethod.POST,
                entity,
                ProductDto.class);

        assertThat(created.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        URI location = created.getHeaders().getLocation();

        assertThat(location).isNotNull();

        ResponseEntity<ProductDto> retrieved = rest.exchange(
                location,
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders()),
                ProductDto.class);

        assertThat(retrieved.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(retrieved.getBody()).isNotNull();

        assertThat(retrieved.getBody().name())
                .isEqualTo("Mechanical Keyboard");
    }

    @Test
    @DisplayName("GET unknown product returns 404 problem detail")
    void unknownProductReturns404() {

        ResponseEntity<ProblemDetail> response = rest.exchange(
                "/api/products/999",
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders()),
                ProblemDetail.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().getDetail())
                .isEqualTo("Product 999 not found");
    }
}
