package model.payment;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
      /** @author Hassan Elbouchouari 22309226 */
public class CardPayment extends Payment {
    private final String cardNumber;
    private final String cardHolderName;
    private final String expiryMmYy;
    private final String cvv;

    public CardPayment(
            String ticketId,
            String plateNumber,
            String spotId,
            double amountDue,
            String cardNumber,
            String cardHolderName,
            String expiryMmYy,
            String cvv
    ) {
        super(
                ticketId,
                plateNumber,
                spotId,
                amountDue,
                amountDue,
                0.0,
                PaymentStatus.PENDING,
                maskCardNumber(cardNumber)
        );
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryMmYy = expiryMmYy;
        this.cvv = cvv;
    }

    @Override
    public String getMethodName() {
        return "CARD";
    }

    @Override
    public void validateAndAuthorize() throws PaymentException {
        if (getAmountDue() <= 0) {
            throw new PaymentException("INVALID_AMOUNT", "Amount due must be greater than 0.");
        }

        String digitsOnly = cardNumber == null ? "" : cardNumber.replaceAll("\\s+", "");
        if (!digitsOnly.matches("\\d{13,19}")) {
            throw new PaymentException("INVALID_CARD_NUMBER", "Card number must be 13 to 19 digits.");
        }

        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new PaymentException("INVALID_CARD_HOLDER", "Cardholder name cannot be empty.");
        }

        validateExpiry(expiryMmYy);

        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            throw new PaymentException("INVALID_CVV", "CVV must be 3 or 4 digits.");
        }

        if (digitsOnly.endsWith("0000")) {
            throw new PaymentException("CARD_DECLINED", "Card transaction was declined by issuer.");
        }

        setStatus(PaymentStatus.COMPLETED);
    }

    private void validateExpiry(String expiry) throws PaymentException {
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new PaymentException("INVALID_EXPIRY", "Expiry date must follow MM/YY format.");
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            YearMonth parsed = YearMonth.parse(expiry.trim(), formatter);
            if (parsed.isBefore(YearMonth.now())) {
                throw new PaymentException("CARD_EXPIRED", "Card has expired.");
            }
        } catch (DateTimeParseException ex) {
            throw new PaymentException("INVALID_EXPIRY", "Unable to parse card expiry date.");
        }
    }

    private static String maskCardNumber(String raw) {
        String digitsOnly = raw == null ? "" : raw.replaceAll("\\s+", "");
        if (digitsOnly.length() < 4) {
            return "****";
        }
        return "**** " + digitsOnly.substring(digitsOnly.length() - 4);
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public String getExpiryMmYy() {
        return expiryMmYy;
    }
}