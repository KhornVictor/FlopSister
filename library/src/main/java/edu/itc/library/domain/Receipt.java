package edu.itc.library.domain;

import java.util.UUID;

public record Receipt(
    String receiptId,
    Money amount
) {

    public Receipt(Money amount) {
        this(UUID.randomUUID().toString(), amount);
    }
}
