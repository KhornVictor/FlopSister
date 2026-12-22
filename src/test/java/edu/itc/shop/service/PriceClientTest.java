
package edu.itc.shop.service;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(PriceClient.class)
@TestPropertySource(properties = "shop.price-api.base-url=")
@DisplayName("Price client tests")
class PriceClientTest {

    @Autowired
    PriceClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    @DisplayName("Parses successful price API response")
    void parsesThePrice() {

        server.expect(requestTo("/prices/KB-01"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                            "sku": "KB-01",
                            "amount": "49.90",
                            "currency": "EUR"
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice("KB-01"))
                .isEqualTo(Money.of("49.90"));

        server.verify();
    }

    @Test
    @DisplayName("Server error becomes PriceUnavailableException")
    void mapsServerError() {

        server.expect(requestTo("/prices/KB-01"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.currentPrice("KB-01"))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("500")
                .hasMessageContaining("KB-01");

        server.verify();
    }
}
