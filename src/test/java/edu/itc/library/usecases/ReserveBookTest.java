package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-03; requirements R3, R8, R10 (use injected java.time.Clock for 3-day hold). */
@Tag("UC-03")
@Tag("R3")
@Tag("R8")
@Tag("R10")
@DisplayName("UC-03 Reserve book")
class ReserveBookTest {

    @Test
    @DisplayName("main success scenario: unavailable title reserved and notification sent when ready")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }

    @Test
    @DisplayName("hold expires after 3 days when uncollected (fixed Clock, R3)")
    void extHoldExpiresAfterThreeDays() {
        fail("not implemented");
    }
}
