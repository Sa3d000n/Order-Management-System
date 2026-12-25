package orders;

import java.util.ArrayList;
import java.util.List;
import payments.PaymentMethod;
import products.Product;

public class Order {
  private final String orderId;
  private final String customerName;
  private final List<OrderItem> items;
  private OrderStatus status;
  private String paymentMethodName;
  private double paymentFee;
  private double amountPaid;

  public Order(String orderId, String customerName) {
    if (customerName == null || customerName.isBlank()) {
      throw new IllegalArgumentException("Customer name cannot be empty.");
    }
    this.orderId = orderId;
    this.customerName = customerName.trim();
    this.items = new ArrayList<>();
    this.status = OrderStatus.PENDING;
    this.paymentMethodName = "";
    this.paymentFee = 0;
    this.amountPaid = 0;
  }

  public String getOrderId() {
    return orderId;
  }

  public String getCustomerName() {
    return customerName;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public String getPaymentMethodName() {
    return paymentMethodName;
  }

  public double getPaymentFee() {
    return paymentFee;
  }

  public double getAmountPaid() {
    return amountPaid;
  }

  public List<OrderItem> getItems() {
    return List.copyOf(items);
  }

  public OrderItem addItem(Product product, int quantity) {
    checkItemsCanChange();
    if (product == null) {
      throw new IllegalArgumentException("Product is required.");
    }
    OrderItem existing = findItem(product.getId());
    if (existing != null) {
      existing.increaseQuantity(quantity);
      return existing;
    }
    OrderItem item = new OrderItem(product, quantity);
    items.add(item);
    return item;
  }

  public void removeItem(String productId) {
    checkItemsCanChange();
    OrderItem item = findItem(productId);
    if (item == null) {
      throw new IllegalArgumentException("Product " + productId + " is not in order " + orderId + ".");
    }
    items.remove(item);
  }

  public double calculateTotal() {
    double total = 0;
    for (OrderItem item : items) {
      total = total + item.getTotal();
    }
    return total;
  }

  public boolean pay(PaymentMethod method) {
    if (method == null) {
      throw new IllegalArgumentException("Payment method is required.");
    }
    checkCanMoveTo(OrderStatus.PAID);
    if (items.isEmpty()) {
      throw new IllegalStateException("Cannot pay for an empty order.");
    }
    double total = calculateTotal();
    double fee = method.calculateFee(total);
    double amount = total + fee;
    if (!method.pay(amount)) {
      return false;
    }
    paymentMethodName = method.getName();
    paymentFee = fee;
    amountPaid = amount;
    status = OrderStatus.PAID;
    return true;
  }

  public void ship() {
    checkCanMoveTo(OrderStatus.SHIPPED);
    status = OrderStatus.SHIPPED;
  }

  public void deliver() {
    checkCanMoveTo(OrderStatus.DELIVERED);
    status = OrderStatus.DELIVERED;
  }

  public double cancel() {
    checkCanMoveTo(OrderStatus.CANCELLED);
    double refund = 0;
    if (status == OrderStatus.PAID) {
      refund = calculateTotal();
    }
    status = OrderStatus.CANCELLED;
    return refund;
  }

  private void checkCanMoveTo(OrderStatus next) {
    if (!status.canMoveTo(next)) {
      throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to " + next + ".");
    }
  }

  private void checkItemsCanChange() {
    if (status != OrderStatus.PENDING) {
      throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
    }
  }

  private OrderItem findItem(String productId) {
    for (OrderItem item : items) {
      if (item.getProduct().getId().equalsIgnoreCase(productId)) {
        return item;
      }
    }
    return null;
  }
}
