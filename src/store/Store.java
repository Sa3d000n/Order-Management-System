package store;

import java.util.ArrayList;
import java.util.List;
import orders.Order;
import products.BulkProduct;
import products.FragileProduct;
import products.Product;
import products.RegularProduct;

public class Store {
  private final List<Product> catalog;
  private final List<Order> orders;
  private int nextOrderNumber;

  public Store() {
    this.catalog = new ArrayList<>();
    this.orders = new ArrayList<>();
    this.nextOrderNumber = 1001;
    catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
    catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
    catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
    catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
    catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
    catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
  }

  public List<Product> getCatalog() {
    return List.copyOf(catalog);
  }

  public Product findProduct(String productId) {
    String id = cleanId(productId);
    for (Product product : catalog) {
      if (product.getId().equalsIgnoreCase(id)) {
        return product;
      }
    }
    throw new IllegalArgumentException("Product not found: " + id);
  }

  public Order createOrder(String customerName) {
    Order order = new Order("ORD-" + nextOrderNumber, customerName);
    orders.add(order);
    nextOrderNumber = nextOrderNumber + 1;
    return order;
  }

  public Order findOrder(String orderId) {
    String id = cleanId(orderId);
    for (Order order : orders) {
      if (order.getOrderId().equalsIgnoreCase(id)) {
        return order;
      }
    }
    throw new IllegalArgumentException("Order not found: " + id);
  }

  public List<Order> getAllOrders() {
    return List.copyOf(orders);
  }

  private String cleanId(String id) {
    if (id == null) {
      return "";
    }
    return id.trim();
  }
}
