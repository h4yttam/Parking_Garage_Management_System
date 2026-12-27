package com.garage.payment;

public class PaymentRequest {
    private final Double cashTendered;
    private final String cardNumber;
    private final String cardHolderName;
    private final String expiryMmYy;
    private final String cvv;

    private PaymentRequest(
            Double cashTendered,
            String cardNumber,
            String cardHolderName,
            String expiryMmYy,
            String cvv
    ) {
        this.cashTendered = cashTendered;
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryMmYy = expiryMmYy;
        this.cvv = cvv;
    }

    public static PaymentRequest forCash(double cashTendered) {
        return new PaymentRequest(cashTendered, null, null, null, null);
    }

    public static PaymentRequest forCard(String cardNumber, String cardHolderName, String expiryMmYy, String cvv) {
        return new PaymentRequest(null, cardNumber, cardHolderName, expiryMmYy, cvv);
    }

    public Double getCashTendered() { return cashTendered; }
    public String getCardNumber() { return cardNumber; }
    public String getCardHolderName() { return cardHolderName; }
    public String getExpiryMmYy() { return expiryMmYy; }
    public String getCvv() { return cvv; }
}