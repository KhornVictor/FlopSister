package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-12; provisional pending OQ-01, includes UC-11 (R10). */
@Tag("UC-12")
@Tag("R10")
@DisplayName("UC-12 Request purchase")
class RequestPurchaseTest {

    @Test
    @DisplayName("main success scenario: authenticated Staff submits title purchase suggestion (OQ-01)")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }
}
