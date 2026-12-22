package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-04; scenarios from specs/UC-04-pay-fine.md. */
@Tag("UC-04")
@Tag("R4")
@Tag("R5")
@Tag("R10")
@DisplayName("UC-04 Pay fine")
class PayFineTest {

    @Test
    @DisplayName("main success scenario: online payment confirmed via CampusPay and fine marked PAID")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }

    @Test
    @DisplayName("3a Member chooses to pay at the library desk (provisional pending OQ-02)")
    void ext3aCashPayment() {
        fail("not implemented");
    }

    @Test
    @DisplayName("4a CampusPay is unreachable")
    void ext4aCampusPayUnreachable() {
        fail("not implemented");
    }

    @Test
    @DisplayName("5a CampusPay declines the payment")
    void ext5aPaymentDeclined() {
        fail("not implemented");
    }
}
