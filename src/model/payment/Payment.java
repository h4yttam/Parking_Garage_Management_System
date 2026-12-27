package model.payment;
import model.ticket.ParkingTicket;
import model.ticket.TicketException;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class Payment {
    private final String paymentId;
    private final ParkingTicket ticket;
    private final double ticketFee;
    private final double processingFee;
    private final double totalAmount;
    private final double amountPaid;
    private final double changeGiven;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final String referenceMask;
    private final LocalDateTime timestamp;

    public Payment(
        ParkingTicket ticket,
        double processingFee,
        double amountPaid,
            double changeGiven,
            PaymentMethod method,
            PaymentStatus status,
            String referenceMask
    ) throws PaymentException {
                if (ticket == null) {
            throw new PaymentException("Ticket cannot be null.");
        }

        if (!ticket.isClosed()) {
            throw new PaymentException("Ticket must be closed before payment.");
        }

        if (ticket.isPaid()) {
            throw new PaymentException("Ticket has already been paid.");
        }

        this.paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.ticket = ticket;
      try {
             this.ticketFee = ticket.calculateFee();
         } catch (TicketException e) {
             throw new PaymentException(e.getMessage());
        }

        if (ticketFee < 0 || !Double.isFinite(ticketFee)) {
            throw new PaymentException("Invalid ticket fee.");
        }

        if (processingFee < 0 || !Double.isFinite(processingFee)) {
            throw new PaymentException("Invalid processing fee.");
        }

        this.processingFee = Math.round(processingFee * 100.0) / 100.0;
        if (amountPaid < 0 || !Double.isFinite(amountPaid)) {
            throw new PaymentException("Invalid payment amount.");
        }
        this.totalAmount = Math.round((ticketFee + this.processingFee) * 100.0) / 100.0;
        this.amountPaid = amountPaid;
        if (changeGiven < 0 || !Double.isFinite(changeGiven)) {
    throw new PaymentException("Invalid change amount.");
        }
        this.changeGiven = changeGiven;
        if (method == null || status == null) {
    throw new PaymentException("Payment method and status cannot be null.");
            }
        this.method = method;
        this.status = status;
        this.referenceMask = referenceMask;
        this.timestamp = LocalDateTime.now();
    }

    public abstract double calculateProcessingFee();
    public abstract void processPayment() throws PaymentException;
    public String getPaymentId() { return paymentId; }
    public ParkingTicket getTicket() { return ticket; }
    public double getTicketFee() { return ticketFee; }
    public double getProcessingFee() { return processingFee; }
    public double getTotalAmount() { return totalAmount; }
    public double getAmountPaid() { return amountPaid; }
    public double getChangeGiven() { return changeGiven; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public String getReferenceMask() { return referenceMask; }
    public LocalDateTime getTimestamp() { return timestamp; }

   public void setStatus(PaymentStatus status) throws PaymentException {
    if (status == null) {
        throw new PaymentException("Payment status cannot be null.");
    }

    this.status = status;
    }
}