package edu.itc.library.infrastructure;

import edu.itc.library.domain.Money;
import edu.itc.library.domain.PaymentGateway;
import edu.itc.library.domain.Receipt;

public class StripePaymentGateway implements PaymentGateway {

    @Override
    public Receipt charge(Money amount, String token) {

        if (amount == null || token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid payment information"
            );
        }

        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be positive"
            );
        }

        System.out.println("Processing payment through Stripe...");
        System.out.println("Amount: " + amount.amount() + " " + amount.currency());

        return new Receipt(amount);
    }
}
