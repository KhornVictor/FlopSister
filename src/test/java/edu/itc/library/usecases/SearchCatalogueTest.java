package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-05; requirement R9 (no authentication required). */
@Tag("UC-05")
@Tag("R9")
@DisplayName("UC-05 Search catalogue")
class SearchCatalogueTest {

    @Test
    @DisplayName("main success scenario: anonymous visitor searches catalogue without authentication")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("authenticated Member searches catalogue and sees copy availability")
    void memberSearchShowsAvailability() {
        fail("not implemented");
    }
}
