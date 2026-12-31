package edu.itc.shop.service;

import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "price-api", pactVersion = PactSpecVersion.V4)
class PriceClientPactTest {

    @Pact(consumer = "shop")
    V4Pact priceForKeyboard(PactDslWithProvider builder) {
        return builder
                .given("product KB-01 has a price")
                .uponReceiving("a request for the current price of KB-01")
                .method("GET")
                .matchPath("/prices/[A-Z0-9-]+", "/prices/KB-01")
                .headers(Map.of(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
                .willRespondWith()
                .status(200)
                .headers(Map.of(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .body(new PactDslJsonBody()
                        .stringMatcher("amount", "^\\d+\\.\\d{2}$", "49.90")
                        .stringMatcher("currency", "^[A-Z]{3}$", "EUR"))
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "priceForKeyboard")
    void readsOnlyAmountAndCurrencyFromPriceApi(MockServer mockServer) {
        PriceClient client = new PriceClient(RestClient.create(mockServer.getUrl()));

        Money price = client.currentPrice("KB-01");

        assertThat(price).isEqualTo(Money.of("49.90"));
    }
}
