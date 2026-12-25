package edu.itc.library.domain;

import java.util.Optional;
import java.util.UUID;

public interface MemberRepository {

    Optional<Member> findById(UUID id);

    Member save(Member member);
}