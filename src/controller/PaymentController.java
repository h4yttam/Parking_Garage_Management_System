
package controller;

import java.util.ArrayList;

import datastore.DataStore;
import model.payment.CardPayment;
import model.payment.CashPayment;
import model.payment.Payment;
import model.payment.PaymentException;
import model.ticket.ParkingTicket;
import observer.DataObserver;

/**
 * Controller for payment management.
 *
 * @author Hassan Elbouchouari 22309226 
 */
public class PaymentController {

    private final DataStore dataStore;

    public PaymentController() {
        dataStore = DataStore.getInstance();
    }

    public void processCashPayment(String ticketId)
            throws PaymentException {

        ParkingTicket ticket = dataStore.getTicket(ticketId);

        if (ticket == null) {
            throw new PaymentException("Ticket not found.");
        }

        CashPayment payment = new CashPayment(ticket);

        dataStore.processAndAddPayment(payment);
    }

    public void processCardPayment(String ticketId, String cardLastFourDigits)throws PaymentException {

        ParkingTicket ticket = dataStore.getTicket(ticketId);

        if (ticket == null) {
            throw new PaymentException("Ticket not found.");
        }

        CardPayment payment =
                new CardPayment(ticket, cardLastFourDigits);

        dataStore.processAndAddPayment(payment);
    }
    public void deletePayment(String paymentId) throws PaymentException {
    dataStore.deletePayment(paymentId);
    }
    public ArrayList<ParkingTicket> getTickets() {
        return dataStore.getTickets();
    }

    public ArrayList<Payment> getPayments() {
        return dataStore.getPayments();
    }

    public void addObserver(DataObserver observer) {
        dataStore.addObserver(observer);
    }
}
