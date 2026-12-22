package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-02; scenarios from specs/UC-02-return-book.md. */
@Tag("UC-02")
@Tag("R2")
@Tag("R4")
@Tag("R8")
@Tag("R10")
@DisplayName("UC-02 Return book")
class ReturnBookTest {

    @Test
    @DisplayName("main success scenario: loan closed and copy status updated")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }

    @Test
    @DisplayName("4a no active loan is found for the Member and copy")
    void ext4aNoActiveLoan() {
        fail("not implemented");
    }

    @Test
    @DisplayName("5a Member reports that the copy is damaged")
    void ext5aDamagedCopy() {
        fail("not implemented");
    }

    @Test
    @DisplayName("6a book is returned late: fine issued (0.50/day), e-mail queued, UC-04 offered")
    void ext6aLateReturn() {
        fail("not implemented");
    }
}
