package edu.itc.library.domain;

import java.util.Optional;

public interface FineRepository {

    Optional<Fine> findById(Long fineId);

    Fine save(Fine fine);
}
