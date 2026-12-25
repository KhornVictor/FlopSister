package edu.itc.library.web;

import java.util.UUID;

public record BorrowRequest(
    UUID memberId,
    String barcode
) {
}