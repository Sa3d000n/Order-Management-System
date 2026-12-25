package orders;

import products.Product;

public class OrderItem {
  private static final int MAX_QUANTITY = 50;

  private final Product product;
  private int quantity;

  public OrderItem(Product product, int quantity) {
    if (product == null) {
      throw new IllegalArgumentException("Product is required.");
    }
    validateQuantity(quantity);
    this.product = product;
    this.quantity = quantity;
  }

  public Product getProduct() {
    return product;
  }

  public int getQuantity() {
    return quantity;
  }

  public double getTotal() {
    return product.calculateItemTotal(quantity);
  }

  public void increaseQuantity(int extra) {
    validateQuantity(extra);
    if (extra > MAX_QUANTITY - quantity) {
      throw new IllegalArgumentException("Quantity per product cannot exceed " + MAX_QUANTITY + ". Current quantity: " + quantity + ".");
    }
    quantity = quantity + extra;
  }

  private static void validateQuantity(int quantity) {
    if (quantity < 1 || quantity > MAX_QUANTITY) {
      throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
    }
  }
}
