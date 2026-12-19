package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;

import jakarta.persistence.PersistenceException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    TestEntityManager em;

    @Autowired
    ProductRepository repo;

    @Test
    void findsByNameIgnoringCase() {
        em.persist(aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .build());
        em.persist(aProduct()
                .withSku("MS-01")
                .withName("Mouse")
                .build());
        em.flush();
        em.clear();

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
        assertThat(repo.findBySku("nope")).isEmpty();
    }

    @Test
    void duplicateSkuIsRejectedByUniqueConstraint() {
        em.persist(aProduct()
                .withSku("DUP-01")
                .withName("First")
                .build());
        em.flush();

        assertThatThrownBy(() -> em.persistAndFlush(aProduct()
                .withSku("DUP-01")
                .withName("Second")
                .build()))
                .isInstanceOf(PersistenceException.class);
    }
}
