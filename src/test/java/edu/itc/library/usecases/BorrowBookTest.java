package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-01; scenarios from specs/UC-01-borrow-book.md. */
@Tag("UC-01")
@Tag("R1")
@Tag("R3")
@Tag("R4")
@Tag("R10")
@DisplayName("UC-01 Borrow book")
class BorrowBookTest {

    @Test
    @DisplayName("main success scenario: loan created, due date assigned, copy marked ON_LOAN")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("2a University IdP rejects the university card")
    void ext2aCardRejected() {
        fail("not implemented");
    }

    @Test
    @DisplayName("4a outstanding fine exceeds 10.00 (R4)")
    void ext4aFineAboveLimit() {
        fail("not implemented");
    }

    @Test
    @DisplayName("6a copy is reserved for another Member (R3)")
    void ext6aCopyReserved() {
        fail("not implemented");
    }

    @Test
    @DisplayName("6b copy is not available")
    void ext6bCopyUnavailable() {
        fail("not implemented");
    }
}
