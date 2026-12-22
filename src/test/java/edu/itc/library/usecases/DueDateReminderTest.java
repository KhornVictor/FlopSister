package edu.itc.library.usecases;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Test plan for UC-10; requirement R8 (test with injected Clock.fixed). */
@Tag("UC-10")
@Tag("R8")
@DisplayName("UC-10 Send due-date reminders")
class DueDateReminderTest {

    @Test
    @DisplayName("main success scenario: queues reminders 2 days before due date (fixed Clock)")
    void mainSuccessScenario() {
        fail("not implemented");
    }

    @Test
    @DisplayName("skips loans not due in exactly 2 days")
    void skipsLoansOutsideReminderWindow() {
        fail("not implemented");
    }
}
