package com.garage.payment;

public interface PaymentProcessor {
    Payment process(
            String ticketId,
            String plateNumber,
            String spotId,
            double amountDue,
            PaymentRequest request
    ) throws PaymentException;

    PaymentMethod supportedMethod();
}