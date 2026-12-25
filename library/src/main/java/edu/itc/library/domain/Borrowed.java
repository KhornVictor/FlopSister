package edu.itc.library.domain;

public record Borrowed(Loan loan) implements BorrowResult {
}