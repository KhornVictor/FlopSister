package edu.itc.library.web;

import java.util.UUID;

public record MemberDto(
    UUID id,
    String name,
    String email,
    MemberKind kind,
    int activeLoans
) {
}
