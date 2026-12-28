package edu.itc.library.service;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Fine;
import edu.itc.library.domain.FineRepository;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.Money;
import edu.itc.library.domain.PaymentGateway;
import edu.itc.library.domain.Receipt;

@Service
public class FineService {

    private final FineRepository fines;
    private final FeePolicy feePolicy;
    private final PaymentGateway paymentGateway;

    @Autowired
    public FineService(
            FineRepository fines,
            FeePolicy feePolicy,
            PaymentGateway paymentGateway) {

        if (fines == null || feePolicy == null || paymentGateway == null) {
            throw new IllegalArgumentException(
                "Fine repository, fee policy and payment gateway are required"
            );
        }

        this.fines = fines;
        this.feePolicy = feePolicy;
        this.paymentGateway = paymentGateway;
    }

    // Compatibility constructor for callers that only assess fees or charge directly
    public FineService(
            FeePolicy feePolicy,
            PaymentGateway paymentGateway) {

        if (feePolicy == null || paymentGateway == null) {
            throw new IllegalArgumentException(
                "Fee policy and payment gateway are required"
            );
        }

        this.fines = null;
        this.feePolicy = feePolicy;
        this.paymentGateway = paymentGateway;
    }

    public Money assess(Loan loan, LocalDate today) {
        return feePolicy.compute(loan, today);
    }

    // Compatibility method for existing callers
    public Money calculateFine(Loan loan, LocalDate today) {
        return assess(loan, today);
    }

    @Transactional
    public Fine pay(Long fineId, String cardToken) {
        if (fines == null) {
            throw new IllegalStateException("Fine repository is not configured");
        }

        Fine fine = fines.findById(fineId)
            .orElseThrow(() -> new NoSuchElementException("Fine not found: " + fineId));

        if (fine.isPaid()) {
            throw new IllegalStateException("Fine is already paid: " + fineId);
        }

        paymentGateway.charge(fine.amount(), cardToken);
        fine.markPaid();
        return fines.save(fine);
    }

    public Receipt payFine(Money amount, String token) {
        return paymentGateway.charge(amount, token);
    }
}
