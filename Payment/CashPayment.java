package model.payment;

public class CashPayment extends Payment {
    private final double cashTendered;
 
    /** @author Hassan Elbouchouari 22309226 */
    public CashPayment(
            String ticketId,
            String plateNumber,
            String spotId,
            double amountDue,
            double cashTendered
    ) {
        super(
                ticketId,
                plateNumber,
                spotId,
                amountDue,
                cashTendered,
                Math.round((cashTendered - amountDue) * 100.0) / 100.0,
                PaymentStatus.PENDING,
                "CASH"
        );
        this.cashTendered = cashTendered;
    }

    @Override
    public String getMethodName() {
        return "CASH";
    }

    @Override
    public void validateAndAuthorize() throws PaymentException {
        if (getAmountDue() <= 0) {
            throw new PaymentException("INVALID_AMOUNT", "Amount due must be greater than 0.");
        }
        if (cashTendered < getAmountDue()) {
            double shortfall = getAmountDue() - cashTendered;
            throw new PaymentException(
                    "INSUFFICIENT_CASH",
                    String.format("Insufficient cash. Short by $%.2f.", shortfall)
            );
        }
        setStatus(PaymentStatus.COMPLETED);
    }

    public double getCashTendered() {
        return cashTendered;
    }
}