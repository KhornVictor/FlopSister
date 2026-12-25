package edu.itc.library.repository;

import edu.itc.library.domain.Copy;
import edu.itc.library.domain.CopyRepository;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCopyRepository
        extends JpaRepository<Copy, String>, CopyRepository {
}