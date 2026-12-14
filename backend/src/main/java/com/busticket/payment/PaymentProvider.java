package com.busticket.payment;

import java.math.BigDecimal;

public interface PaymentProvider {
    String name();
    String createPaymentReference(Long bookingId, BigDecimal amount);
    boolean verifySignature(String payload, String signature);
}

