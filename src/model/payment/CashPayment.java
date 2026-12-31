
package model.payment;

import model.ticket.ParkingTicket;

/**
 * Represents a cash payment.
 * @author Hassan Elbouchouari 22309226 
 */
public class CashPayment extends Payment {

    public CashPayment(
        String paymentId,ParkingTicket ticket,double ticketFee,double processingFee, double totalAmount,java.time.LocalDateTime paymentDate,String paymentStatus) throws PaymentException {

         super(paymentId, ticket, ticketFee, processingFee,totalAmount, paymentDate, paymentStatus);
    }


    public CashPayment(model.ticket.ParkingTicket ticket)
            throws PaymentException {
        super(ticket);
    }

    @Override
    public double calculateProcessingFee() {
        return 0.0;
    }

    @Override
    public void processPayment() throws PaymentException {
        completePayment();
    }
}
