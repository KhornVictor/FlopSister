package edu.itc.library.domain;

public record Rejected(String reason) implements BorrowResult {
}