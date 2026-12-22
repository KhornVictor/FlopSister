package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-11; requirements R1, R10. */
@Tag("UC-11")
@Tag("R1")
@Tag("R10")
@DisplayName("UC-11 Authenticate")
class AuthenticateTest {

    @Test
    @DisplayName("main success scenario: valid university card accepted via University IdP")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("invalid university card rejected by University IdP")
    void extInvalidCardRejected() {
        fail("not implemented");
    }

    @Test
    @DisplayName("verifies no member password is stored by the system (R10)")
    void neverStoresPasswords() {
        fail("not implemented");
    }
}
