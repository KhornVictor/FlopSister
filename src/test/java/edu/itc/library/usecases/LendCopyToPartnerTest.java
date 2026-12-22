package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-16; requirement R14. */
@Tag("UC-16")
@Tag("R14")
@DisplayName("UC-16 Lend copy to partner")
class LendCopyToPartnerTest {

    @Test
    @DisplayName("main success scenario: eligible copy loaned to partner library via ILL Hub")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("requested copy is unavailable or already on loan")
    void extCopyUnavailable() {
        fail("not implemented");
    }

    @Test
    @DisplayName("requested copy is reserved for a campus Member")
    void extCopyReservedForMember() {
        fail("not implemented");
    }
}
