package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-08; requirement R7. */
@Tag("UC-08")
@Tag("R7")
@DisplayName("UC-08 Extend loan")
class ExtendLoanTest {

    @Test
    @DisplayName("main success scenario: loan extended and reason recorded")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("refuse extension when no reason is provided")
    void extMissingReason() {
        fail("not implemented");
    }
}
