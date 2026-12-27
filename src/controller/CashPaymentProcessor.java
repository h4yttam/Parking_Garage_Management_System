package controller;
import model.payment.Payment;
import model.payment.PaymentException;
import model.payment.PaymentMethod;
import model.payment.PaymentStatus;

public class CashPaymentProcessor implements PaymentProcessor {

    @Override
    public Payment process(
            String ticketId,
            String plateNumber,
            String spotId,
            double amountDue,
            PaymentRequest request
    ) throws PaymentException {
        if (request == null || request.getCashTendered() == null) {
            throw new PaymentException("MISSING_CASH", "Cash tendered amount is required.");
        }

        double cashTendered = request.getCashTendered();
        if (cashTendered < amountDue) {
            double shortfall = amountDue - cashTendered;
            throw new PaymentException(
                    "INSUFFICIENT_CASH",
                    String.format("Insufficient cash. Short by $%.2f.", shortfall)
            );
        }

        double change = Math.round((cashTendered - amountDue) * 100.0) / 100.0;
        return new Payment(
                ticketId,
                plateNumber,
                spotId,
                amountDue,
                cashTendered,
                change,
                PaymentMethod.CASH,
                PaymentStatus.COMPLETED,
                "CASH"
        );
    }

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CASH;
    }
}