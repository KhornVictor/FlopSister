package edu.itc.library.web;

import java.time.LocalDate;
import java.util.UUID;

public record BorrowResponse(
    boolean success,
    UUID loanId,
    LocalDate dueOn,
    String reason
) {
}