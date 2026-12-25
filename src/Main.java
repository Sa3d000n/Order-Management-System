import java.util.List;
import java.util.Scanner;
import orders.Order;
import orders.OrderItem;
import payments.CardPayment;
import payments.CashOnDelivery;
import payments.PaymentMethod;
import payments.WalletPayment;
import products.Product;
import store.Store;

public class Main {
  private static final String LINE = "----------------------------------------------";

  private static final Store store = new Store();
  private static final Scanner scanner = new Scanner(System.in);

  public static void main(String[] args) {
    boolean running = true;
    while (running) {
      printMenu();
      try {
        int choice = readInt("Choose an option: ");
        running = handleChoice(choice);
      } catch (IllegalArgumentException | IllegalStateException exception) {
        System.out.println("Error: " + exception.getMessage());
      }
    }
    System.out.println("Goodbye!");
  }

  private static void printMenu() {
    System.out.println();
    System.out.println("===== ShopEase Order Manager =====");
    System.out.println("1. View products");
    System.out.println("2. Create new order");
    System.out.println("3. Add product to order");
    System.out.println("4. Remove product from order");
    System.out.println("5. View order details");
    System.out.println("6. Pay for order");
    System.out.println("7. Ship order");
    System.out.println("8. Mark order as delivered");
    System.out.println("9. Cancel order");
    System.out.println("10. View all orders");
    System.out.println("0. Exit");
  }

  private static boolean handleChoice(int choice) {
    switch (choice) {
      case 1 -> viewProducts();
      case 2 -> createOrder();
      case 3 -> addProduct();
      case 4 -> removeProduct();
      case 5 -> viewOrder();
      case 6 -> payForOrder();
      case 7 -> shipOrder();
      case 8 -> deliverOrder();
      case 9 -> cancelOrder();
      case 10 -> viewAllOrders();
      case 0 -> {
        return false;
      }
      default -> System.out.println("Error: Invalid option. Please choose a number from the menu.");
    }
    return true;
  }

  private static void viewProducts() {
    System.out.println("--- Product Catalog ---");
    System.out.printf("%-4s %-18s %10s  %s%n", "ID", "Name", "Price", "Pricing");
    for (Product product : store.getCatalog()) {
      System.out.printf("%-4s %-18s %10s  %s%n", product.getId(), product.getName(), formatMoney(product.getBasePrice()), product.getPricingNote());
    }
  }

  private static void createOrder() {
    String customerName = readText("Customer name: ");
    Order order = store.createOrder(customerName);
    System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName() + ". Status: " + order.getStatus());
  }

  private static void addProduct() {
    Order order = readOrder();
    Product product = readProduct();
    int quantity = readInt("Quantity: ");
    OrderItem item = order.addItem(product, quantity);
    System.out.println("Added " + quantity + " x " + product.getName() + " to " + order.getOrderId() + ". Now: quantity " + item.getQuantity() + ", line total " + formatMoney(item.getTotal()));
  }

  private static void removeProduct() {
    Order order = readOrder();
    Product product = readProduct();
    order.removeItem(product.getId());
    System.out.println("Removed " + product.getId() + " from " + order.getOrderId() + ". New total: " + formatMoney(order.calculateTotal()));
  }

  private static void viewOrder() {
    Order order = readOrder();
    System.out.println(LINE);
    System.out.println("Order: " + order.getOrderId() + "   Customer: " + order.getCustomerName());
    System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
    System.out.println(LINE);
    printItems(order.getItems());
    System.out.println(LINE);
    System.out.println("Order Total: " + formatMoney(order.calculateTotal()));
    if (!order.getPaymentMethodName().isEmpty()) {
      System.out.println("Paid with: " + order.getPaymentMethodName());
      System.out.println("Fee: " + formatMoney(order.getPaymentFee()) + " | Amount charged: " + formatMoney(order.getAmountPaid()));
    }
  }

  private static void printItems(List<OrderItem> items) {
    if (items.isEmpty()) {
      System.out.println("(no items yet)");
      return;
    }
    System.out.printf("%-3s %-20s %5s %14s%n", "#", "Product", "Qty", "Line Total");
    for (int i = 0; i < items.size(); i++) {
      OrderItem item = items.get(i);
      System.out.printf("%-3d %-20s %5d %14s%n", i + 1, item.getProduct().getName(), item.getQuantity(), formatMoney(item.getTotal()));
    }
  }

  private static void payForOrder() {
    Order order = readOrder();
    System.out.println("Order total: " + formatMoney(order.calculateTotal()));
    PaymentMethod method = readPaymentMethod();
    boolean paid = order.pay(method);
    if (!paid) {
      System.out.println("Payment declined by " + method.getName() + ". Order " + order.getOrderId() + " is still " + order.getStatus() + ".");
      return;
    }
    System.out.println("Payment successful with " + order.getPaymentMethodName() + ".");
    System.out.println("Order total: " + formatMoney(order.calculateTotal()) + " | Fee: " + formatMoney(order.getPaymentFee()) + " | Amount charged: " + formatMoney(order.getAmountPaid()));
    printNewStatus(order);
  }

  private static PaymentMethod readPaymentMethod() {
    System.out.println("Payment method: 1. Cash on Delivery  2. Card  3. Wallet");
    int choice = readInt("Choose method: ");
    return switch (choice) {
      case 1 -> new CashOnDelivery();
      case 2 -> readCard();
      case 3 -> readWallet();
      default -> throw new IllegalArgumentException("Invalid payment method. Please choose 1, 2 or 3.");
    };
  }

  private static PaymentMethod readCard() {
    String cardHolderName = readText("Card holder name: ");
    String cardNumber = readText("Card number: ");
    double availableLimit = readAmount("Available limit: ");
    return new CardPayment(cardHolderName, cardNumber, availableLimit);
  }

  private static PaymentMethod readWallet() {
    String phoneNumber = readText("Phone number: ");
    double balance = readAmount("Balance: ");
    return new WalletPayment(phoneNumber, balance);
  }

  private static void shipOrder() {
    Order order = readOrder();
    order.ship();
    printNewStatus(order);
  }

  private static void deliverOrder() {
    Order order = readOrder();
    order.deliver();
    printNewStatus(order);
  }

  private static void cancelOrder() {
    Order order = readOrder();
    double refund = order.cancel();
    printNewStatus(order);
    if (refund > 0) {
      System.out.println("Refund: " + formatMoney(refund) + " (the payment fee of " + formatMoney(order.getPaymentFee()) + " is not refunded)");
    } else {
      System.out.println("No refund is needed.");
    }
  }

  private static void viewAllOrders() {
    List<Order> orders = store.getAllOrders();
    if (orders.isEmpty()) {
      System.out.println("No orders yet.");
      return;
    }
    System.out.println("--- All Orders ---");
    System.out.printf("%-10s %-20s %5s %12s  %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
    for (Order order : orders) {
      System.out.printf("%-10s %-20s %5d %12s  %s%n", order.getOrderId(), order.getCustomerName(), order.getItems().size(), formatMoney(order.calculateTotal()), order.getStatus());
    }
  }

  private static void printNewStatus(Order order) {
    System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
  }

  private static Order readOrder() {
    return store.findOrder(readText("Order ID: "));
  }

  private static Product readProduct() {
    return store.findProduct(readText("Product ID: "));
  }

  private static String readText(String prompt) {
    System.out.print(prompt);
    return scanner.nextLine().trim();
  }

  private static int readInt(String prompt) {
    String text = readText(prompt);
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException("Please enter a valid number.");
    }
  }

  private static double readAmount(String prompt) {
    String text = readText(prompt);
    if (!text.matches("-?[0-9]+(\\.[0-9]+)?")) {
      throw new IllegalArgumentException("Please enter a valid number.");
    }
    return Double.parseDouble(text);
  }

  private static String formatMoney(double amount) {
    return String.format("%.2f", amount);
  }
}
