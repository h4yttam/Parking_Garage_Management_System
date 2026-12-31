
package model.payment;

import model.ticket.ParkingTicket;

/**
 * Represents a card payment.
 *
 * @author Hassan Elbouchouari 22309226 S
 */
public class CardPayment extends Payment {

    private final String cardLastFourDigits;

    public CardPayment(String paymentId,ParkingTicket ticket,double ticketFee, double processingFee,double totalAmount, java.time.LocalDateTime paymentDate,String paymentStatus,String cardLastFourDigits) throws PaymentException {

    super(paymentId, ticket, ticketFee, processingFee,totalAmount, paymentDate, paymentStatus);

    if (cardLastFourDigits == null|| !cardLastFourDigits.matches("\\d{4}")) {
        throw new PaymentException("Invalid card digits.");
     }

    this.cardLastFourDigits = cardLastFourDigits;
    }


    public CardPayment(ParkingTicket ticket, String cardLastFourDigits)
            throws PaymentException {

        super(ticket);

        if (cardLastFourDigits == null
                || !cardLastFourDigits.matches("\\d{4}")) {
            throw new PaymentException(
                    "Card's last four digits must contain exactly four digits.");
        }

        this.cardLastFourDigits = cardLastFourDigits;
    }

    @Override
    public double calculateProcessingFee() {
        return roundToTwoDecimals(getTicketFee() * 0.025);
    }

    @Override
    public void processPayment() throws PaymentException {
        completePayment();
    }

    public String getCardLastFourDigits() {
        return cardLastFourDigits;
    }
}
