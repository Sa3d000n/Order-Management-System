package payments;

public class CashOnDelivery implements PaymentMethod {
  private static final double DELIVERY_FEE = 25.00;
  private static final double MAX_CASH_AMOUNT = 5000.00;

  @Override
  public String getName() {
    return "Cash on Delivery";
  }

  @Override
  public double calculateFee(double orderTotal) {
    return DELIVERY_FEE;
  }

  @Override
  public boolean pay(double amount) {
    return amount <= MAX_CASH_AMOUNT;
  }
}
