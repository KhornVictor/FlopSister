package edu.itc.library.web;

import java.time.LocalDate;
import java.util.UUID;

public record LoanDto(
    UUID loanId,
    UUID memberId,
    String barcode,
    LocalDate borrowedOn,
    LocalDate dueOn,
    LocalDate returnedOn
) {
}
