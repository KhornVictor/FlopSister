package edu.itc.library.config;

import java.math.BigDecimal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import edu.itc.library.domain.DailyFeePolicy;
import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Money;
import edu.itc.library.domain.NotificationChannel;
import edu.itc.library.domain.PaymentGateway;
import edu.itc.library.infrastructure.EmailChannel;
import edu.itc.library.infrastructure.SmsChannel;
import edu.itc.library.infrastructure.StripePaymentGateway;

@Configuration
public class LibraryConfig {

    @Bean
    public FeePolicy feePolicy() {
        return new DailyFeePolicy(
            "USD",
            new Money(new BigDecimal("0.50"), "USD"),
            new Money(new BigDecimal("20.00"), "USD")
        );
    }

    @Bean
    public PaymentGateway paymentGateway() {
        return new StripePaymentGateway();
    }

    @Bean
    public NotificationChannel emailChannel() {
        return new EmailChannel();
    }

    @Bean
    public NotificationChannel smsChannel() {
        return new SmsChannel();
    }
}