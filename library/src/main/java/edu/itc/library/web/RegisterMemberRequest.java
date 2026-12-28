package edu.itc.library.web;

import edu.itc.library.domain.ContactPreference;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterMemberRequest(
    @NotBlank String name,
    @NotBlank @jakarta.validation.constraints.Email String email,
    String phoneNumber,
    @NotNull MemberKind kind,
    String studentNo,
    String programme,
    String department,
    ContactPreference contactPreference
) {
}
