package edu.itc.library.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public record Isbn(String value) {

    public Isbn {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ISBN is required");
        }
    }
}