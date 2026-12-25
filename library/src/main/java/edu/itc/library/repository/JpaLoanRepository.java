package edu.itc.library.repository;

import edu.itc.library.domain.Loan;
import edu.itc.library.domain.LoanRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface JpaLoanRepository
        extends JpaRepository<Loan, UUID>, LoanRepository {

    @Override
    @Query("""
        SELECT l FROM Loan l
        WHERE l.returnedOn IS NULL
        AND l.dueOn < :today
        """)
    List<Loan> findOverdue(@Param("today") LocalDate today);
}