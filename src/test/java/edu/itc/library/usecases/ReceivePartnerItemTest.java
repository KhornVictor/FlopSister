package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-14; requirements R8, R12. */
@Tag("UC-14")
@Tag("R8")
@Tag("R12")
@DisplayName("UC-14 Receive partner item")
class ReceivePartnerItemTest {

    @Test
    @DisplayName("main success scenario: receipt logged, hold window set, arrival e-mail queued")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("partner item arrives damaged and is quarantined before lending")
    void extItemArrivesDamaged() {
        fail("not implemented");
    }

    @Test
    @DisplayName("ILL Hub acknowledgement unreachable: confirmation queued for retry")
    void extHubAcknowledgementFailed() {
        fail("not implemented");
    }
}
