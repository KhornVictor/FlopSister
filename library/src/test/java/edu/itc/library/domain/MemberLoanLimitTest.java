package edu.itc.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MemberLoanLimitTest {

    private final LocalDate today = LocalDate.of(2026, 9, 25);

    @Test
    void studentCannotExceedFiveLoans() {

        Member ann = new Student(
            UUID.randomUUID(),
            "Ann",
            new Email("ann@itc.edu"),
            "S-1001"
        );

        Book book = new Book(
            "978-0134685991",
            "Effective Java"
        );

        for (int i = 0; i < 5; i++) {
            assertInstanceOf(
                Borrowed.class,
                ann.borrow(book.addCopy("BC-" + i, "A1"), today)
            );
        }

        Copy sixthCopy = book.addCopy("BC-6", "A1");
        BorrowResult sixth = ann.borrow(sixthCopy, today);

        switch (sixth) {
            case Rejected r ->
                assertEquals("loan limit 5 reached", r.reason());

            case Borrowed b ->
                fail("Sixth loan must be rejected");
        }

        assertEquals(5, ann.activeLoans().size());
        assertEquals(CopyStatus.AVAILABLE, sixthCopy.status());
    }

    @Test
    void staffMayHoldTenLoans() {

        Member staff = new Staff(
            UUID.randomUUID(),
            "John",
            new Email("john@itc.edu"),
            "Computer Science"
        );

        Book book = new Book(
            "978-0134685991",
            "Effective Java"
        );

        for (int i = 0; i < 10; i++) {

            BorrowResult result = staff.borrow(
                book.addCopy("STAFF-" + i, "B1"),
                today
            );

            switch (result) {
                case Borrowed b ->
                    assertEquals(
                        today.plusDays(30),
                        b.loan().dueOn()
                    );

                case Rejected r ->
                    fail("Staff loan rejected: " + r.reason());
            }
        }

        assertEquals(10, staff.activeLoans().size());

        BorrowResult eleventh = staff.borrow(
            book.addCopy("STAFF-11", "B1"),
            today
        );

        switch (eleventh) {
            case Rejected r ->
                assertEquals("loan limit 10 reached", r.reason());

            case Borrowed b ->
                fail("Eleventh loan must be rejected");
        }
    }

    @Test
    void studentDueDateIsFourteenDays() {

        Member student = new Student(
            UUID.randomUUID(),
            "Alice",
            new Email("alice@itc.edu"),
            "S-1002"
        );

        Book book = new Book(
            "978-0134685991",
            "Effective Java"
        );

        Copy copy = book.addCopy("BC-DUE", "C1");

        BorrowResult result = student.borrow(copy, today);

        switch (result) {
            case Borrowed b -> {
                assertEquals(today, b.loan().borrowedOn());
                assertEquals(today.plusDays(14), b.loan().dueOn());
                assertEquals(CopyStatus.ON_LOAN, copy.status());
            }

            case Rejected r ->
                fail("Borrowing failed: " + r.reason());
        }
    }

    @Test
    void copyOnLoanIsRejected() {

        Member first = new Student(
            UUID.randomUUID(),
            "Alice",
            new Email("alice@itc.edu"),
            "S-1002"
        );

        Member second = new Student(
            UUID.randomUUID(),
            "Bob",
            new Email("bob@itc.edu"),
            "S-1003"
        );

        Book book = new Book(
            "978-0134685991",
            "Effective Java"
        );

        Copy copy = book.addCopy("BC-SHARED", "D1");

        assertInstanceOf(
            Borrowed.class,
            first.borrow(copy, today)
        );

        BorrowResult result = second.borrow(copy, today);

        switch (result) {
            case Rejected r ->
                assertEquals("copy not available", r.reason());

            case Borrowed b ->
                fail("An unavailable copy must be rejected");
        }

        assertEquals(1, first.activeLoans().size());
        assertEquals(0, second.activeLoans().size());
        assertEquals(CopyStatus.ON_LOAN, copy.status());
    }
}