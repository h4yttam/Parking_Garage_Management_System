
package model.payment;

import java.time.LocalDateTime;
import java.util.UUID;

import model.ticket.ParkingTicket;
import model.ticket.TicketException;

/**
 * Abstract parent class for all payment types.
 *
 * @author HASSAN ELBOUCHOUARI 22309226
 */
public abstract class Payment {

    private final String paymentId;
    private final ParkingTicket ticket;
    private double ticketFee;
    private double processingFee;
    private double totalAmount;
    private final LocalDateTime paymentDate;
    private String paymentStatus;

    protected Payment(String paymentId,ParkingTicket ticket,double ticketFee,double processingFee,double totalAmount,LocalDateTime paymentDate,String paymentStatus) throws PaymentException {

    if (paymentId == null || paymentId.trim().isEmpty()) {
        throw new PaymentException("Payment ID cannot be empty.");
    }

    if (ticket == null || paymentDate == null) {
        throw new PaymentException("Invalid payment record.");
    }

    if (!Double.isFinite(ticketFee) || ticketFee < 0|| !Double.isFinite(processingFee) || processingFee < 0 || !Double.isFinite(totalAmount) || totalAmount < 0) {
        throw new PaymentException("Invalid payment amounts.");
    }

    if (!"Completed".equals(paymentStatus)) {
        throw new PaymentException("Invalid payment status.");
    }

    this.paymentId = paymentId.trim();
    this.ticket = ticket;
    this.ticketFee = ticketFee;
    this.processingFee = processingFee;
    this.totalAmount = totalAmount;
    this.paymentDate = paymentDate;
    this.paymentStatus = paymentStatus;
    }


    public Payment(ParkingTicket ticket) throws PaymentException {

        if (ticket == null) {
            throw new PaymentException("Ticket cannot be null.");
        }

        this.paymentId = "PAY-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        this.ticket = ticket;
        this.ticketFee = 0.0;
        this.processingFee = 0.0;
        this.totalAmount = 0.0;
        this.paymentDate = LocalDateTime.now();
        this.paymentStatus = "Pending";
    }

    public abstract double calculateProcessingFee();

    public abstract void processPayment() throws PaymentException;

    protected void completePayment() throws PaymentException {

        if (!ticket.isClosed()) {
            throw new PaymentException("Ticket must be closed before payment.");
        }

        if (ticket.isPaid()) {
            throw new PaymentException("Ticket has already been paid.");
        }

        try {
            ticketFee = ticket.calculateFee();
        } catch (TicketException ex) {
            throw new PaymentException(ex.getMessage());
        }

        if (!Double.isFinite(ticketFee) || ticketFee < 0) {
            throw new PaymentException("Invalid ticket fee.");
        }

        processingFee = roundToTwoDecimals(calculateProcessingFee());

        if (!Double.isFinite(processingFee) || processingFee < 0) {
            throw new PaymentException("Invalid processing fee.");
        }

        totalAmount = roundToTwoDecimals(ticketFee + processingFee);

        try {
            ticket.markAsPaid();
        } catch (TicketException ex) {
            throw new PaymentException(ex.getMessage());
        }

        paymentStatus = "Completed";
    }

    protected double roundToTwoDecimals(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public ParkingTicket getTicket() {
        return ticket;
    }

    public double getTicketFee() {
        return ticketFee;
    }

    public double getProcessingFee() {
        return processingFee;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}
