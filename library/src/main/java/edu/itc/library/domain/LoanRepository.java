package edu.itc.library.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRepository {

    Optional<Loan> findById(UUID id);

    Loan save(Loan loan);

    List<Loan> findOverdue(LocalDate today);
}