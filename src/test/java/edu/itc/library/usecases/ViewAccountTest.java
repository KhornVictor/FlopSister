package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-06; requirements R9, R10. */
@Tag("UC-06")
@Tag("R9")
@Tag("R10")
@DisplayName("UC-06 View my account")
class ViewAccountTest {

    @Test
    @DisplayName("main success scenario: displays current loans, reservations, and fines")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }
}
