package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-09; requirements R4, R7. */
@Tag("UC-09")
@Tag("R4")
@Tag("R7")
@DisplayName("UC-09 Waive fine")
class WaiveFineTest {

    @Test
    @DisplayName("main success scenario: fine waived and reason recorded")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("refuse waiver when no reason is provided")
    void extMissingReason() {
        fail("not implemented");
    }
}
