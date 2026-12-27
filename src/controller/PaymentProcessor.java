package controller;
import model.payment.Payment;
import model.payment.PaymentException;
import model.payment.PaymentMethod;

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