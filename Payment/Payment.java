package com.garage.payment;

import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private final String paymentId;
    private final String ticketId;
    private final String plateNumber;
    private final String spotId;
    private final double amountDue;
    private final double amountPaid;
    private final double changeGiven;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final String referenceMask;
    private final LocalDateTime timestamp;

    public Payment(
            String ticketId,
            String plateNumber,
            String spotId,
            double amountDue,
            double amountPaid,
            double changeGiven,
            PaymentMethod method,
            PaymentStatus status,
            String referenceMask
    ) {
        this.paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.ticketId = ticketId;
        this.plateNumber = plateNumber;
        this.spotId = spotId;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.changeGiven = changeGiven;
        this.method = method;
        this.status = status;
        this.referenceMask = referenceMask;
        this.timestamp = LocalDateTime.now();
    }

    public String getPaymentId() { return paymentId; }
    public String getTicketId() { return ticketId; }
    public String getPlateNumber() { return plateNumber; }
    public String getSpotId() { return spotId; }
    public double getAmountDue() { return amountDue; }
    public double getAmountPaid() { return amountPaid; }
    public double getChangeGiven() { return changeGiven; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public String getReferenceMask() { return referenceMask; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}