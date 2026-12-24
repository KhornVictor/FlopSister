package edu.itc.library.domain;

import edu.itc.library.domain.Money;

public interface PaymentGateway {

    Receipt charge(Money amount, String token);
}
