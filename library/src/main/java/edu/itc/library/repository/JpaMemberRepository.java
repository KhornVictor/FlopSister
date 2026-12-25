package edu.itc.library.repository;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.MemberRepository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaMemberRepository
        extends JpaRepository<Member, UUID>, MemberRepository {
}