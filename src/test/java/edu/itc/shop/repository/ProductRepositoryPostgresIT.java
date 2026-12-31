
package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.Products;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@DisplayName("PostgreSQL repository integration tests")
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    ProductRepository repo;

    @Test
    @DisplayName("Derived query runs on real PostgreSQL")
    void derivedQueryRunsOnRealPostgres() {

        repo.save(Products.keyboard());
        repo.save(Products.soldOutMouse());
        repo.flush();

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
    @DisplayName("Native ILIKE query runs on real PostgreSQL")
    void nativeIlikeQueryRunsOnRealPostgres() {

        repo.save(Products.keyboard());
        repo.save(Products.soldOutMouse());
        repo.flush();

        assertThat(repo.searchByPattern("%KEY%"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }
}
