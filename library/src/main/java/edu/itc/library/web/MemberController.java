package edu.itc.library.web;

import edu.itc.library.domain.Email;
import edu.itc.library.domain.Member;
import edu.itc.library.domain.Staff;
import edu.itc.library.domain.Student;
import edu.itc.library.service.MemberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<MemberDto> register(
            @Valid @RequestBody RegisterMemberRequest request) {

        Member member = switch (request.kind()) {
            case STUDENT -> {
                if (request.studentNo() == null || request.studentNo().isBlank()) {
                    yield null;
                }
                yield new Student(
                    UUID.randomUUID(),
                    request.name(),
                    new Email(request.email()),
                    request.phoneNumber(),
                    request.studentNo(),
                    request.programme(),
                    request.contactPreference()
                );
            }
            case STAFF -> {
                if (request.department() == null || request.department().isBlank()) {
                    yield null;
                }
                yield new Staff(
                    UUID.randomUUID(),
                    request.name(),
                    new Email(request.email()),
                    request.phoneNumber(),
                    request.department(),
                    request.contactPreference()
                );
            }
        };

        if (member == null) {
            return ResponseEntity.badRequest().build();
        }

        Member saved = memberService.register(member);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberDto> get(@PathVariable UUID id) {
        return memberService.find(id)
            .map(MemberController::toDto)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static MemberDto toDto(Member member) {
        MemberKind kind = switch (member) {
            case Student ignored -> MemberKind.STUDENT;
            case Staff ignored -> MemberKind.STAFF;
            default -> throw new IllegalStateException(
                "Unsupported member subtype: " + member.getClass().getName()
            );
        };
        return new MemberDto(
            member.getMemberId(),
            member.getName(),
            member.getEmail(),
            kind,
            member.activeLoans().size()
        );
    }
}
