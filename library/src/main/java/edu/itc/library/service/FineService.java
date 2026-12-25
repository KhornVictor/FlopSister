
package edu.itc.library.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.Money;
import edu.itc.library.domain.PaymentGateway;
import edu.itc.library.domain.Receipt;

@Service
public class FineService {

    private final FeePolicy feePolicy;
    private final PaymentGateway paymentGateway;

    public FineService(
            FeePolicy feePolicy,
            PaymentGateway paymentGateway) {

        if (feePolicy == null || paymentGateway == null) {
            throw new IllegalArgumentException(
                "Fee policy and payment gateway are required"
            );
        }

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

    public Receipt payFine(Money amount, String token) {
        return paymentGateway.charge(amount, token);
    }
}
