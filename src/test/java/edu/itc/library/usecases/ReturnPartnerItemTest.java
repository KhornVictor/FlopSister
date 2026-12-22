package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-15; requirements R4, R13. */
@Tag("UC-15")
@Tag("R4")
@Tag("R13")
@DisplayName("UC-15 Return partner item")
class ReturnPartnerItemTest {

    @Test
    @DisplayName("main success scenario: dispatch recorded and partner library notified via ILL Hub")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("partner item overdue: overdue fine issued and UC-04 Pay fine offered")
    void extPartnerItemOverdue() {
        fail("not implemented");
    }

    @Test
    @DisplayName("ILL Hub unreachable: return notice queued for retry")
    void extHubUnreachable() {
        fail("not implemented");
    }
}
