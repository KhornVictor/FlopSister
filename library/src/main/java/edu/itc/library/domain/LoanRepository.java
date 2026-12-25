package edu.itc.library.domain;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository {

    Loan save(Loan loan);

    List<Loan> findOverdue(LocalDate today);
}