package datastore;

import model.payment.Payment;
import model.payment.PaymentException;
import model.payment.PaymentStatus;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


/** @author Hassan Elbouchouari 22309226 */

public class DataStore {
    private static DataStore instance;
    private final List<Payment> payments = new CopyOnWriteArrayList<>();

    private DataStore() {
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public Payment processPayment(Payment payment) throws PaymentException {
        if (payment == null) {
            throw new PaymentException("INVALID_PAYMENT", "Payment cannot be null.");
        }
        if (payment.getTicketId() == null || payment.getTicketId().isBlank()) {
            throw new PaymentException("INVALID_TICKET", "Ticket ID is required.");
        }
        try {
            payment.validateAndAuthorize();
            payments.add(payment);
            return payment;
        } catch (PaymentException ex) {
            payment.setStatus(PaymentStatus.FAILED);
            payments.add(payment);
            throw ex;
        }
    }



    public void refundPayment(String paymentId) throws PaymentException {
        for (Payment payment : payments) {
            if (payment.getPaymentId().equals(paymentId)) {
                if (payment.getStatus() != PaymentStatus.COMPLETED) {
                    throw new PaymentException("INVALID_REFUND", "Only completed payments can be refunded.");
                }
                payment.setStatus(PaymentStatus.REFUNDED);
                return;
            }
        }
        throw new PaymentException("PAYMENT_NOT_FOUND", "Payment not found: " + paymentId);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public double getTotalCollected() {
        return payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .mapToDouble(Payment::getAmountDue)
                .sum();
    }
}