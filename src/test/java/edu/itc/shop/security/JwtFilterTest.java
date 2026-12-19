package edu.itc.shop.security;

import java.util.List;

import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.ProductController;

import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtFilter.class})
class JwtFilterTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    void noHeaderReturns401AndDoesNotCallJwtService() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());

        then(jwt).shouldHaveNoInteractions();
    }

    @Test
    void validBearerTokenAuthenticatesAlice() throws Exception {
        given(jwt.parse("good")).willReturn(
                new JwtClaims("alice", List.of("ROLE_USER")));

        mvc.perform(get("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer good"))
                .andExpect(status().isOk())
                .andExpect(SecurityMockMvcResultMatchers.authenticated().withUsername("alice"));
                
    }

    @Test
    void expiredBearerTokenReturns401WithDetail() throws Exception {
        given(jwt.parse("old")).willThrow(new JwtException("expired"));

        mvc.perform(get("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer old"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(content().json("""
                        {"status":401,"detail":"expired"}
                        """, false));
    }
}
