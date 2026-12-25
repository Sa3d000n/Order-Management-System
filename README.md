# Assignment 6 - Order Management System

A console application for the ShopEase store.

## Java version

Java 25. It also compiles and runs on Java 21.

## How to compile and run

Run these commands from the project folder:

```
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

In IntelliJ IDEA, open the folder and run `src/Main.java`.

## Project structure

- `src/Main.java` - console menu
- `src/products` - Product, RegularProduct, BulkProduct, FragileProduct
- `src/payments` - PaymentMethod, CashOnDelivery, CardPayment, WalletPayment
- `src/orders` - OrderStatus, OrderItem, Order
- `src/store` - Store

## Sample run

`sample-run.txt` contains the output of one full run.

## Not working yet

Nothing. All the required features work.
