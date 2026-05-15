package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class Product {
    String name;
    double price;
    int stock;

    Product(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    @Override
    public String toString() {
        return name + " (stock: " + stock + ", $" + price + ")";
    }
}

class Order {
    int orderId;
    String productName;
    int quantity;

    Order(int orderId, String productName, int quantity) {
        this.orderId = orderId;
        this.productName = productName;
        this.quantity = quantity;
    }
}

class OrderConfirmation {
    int orderId;
    String status;
    double total;

    OrderConfirmation(int orderId, String status, double total) {
        this.orderId = orderId;
        this.status = status;
        this.total = total;
    }

    @Override
    public String toString() {
        return "Pedido #" + orderId + " | " + status + " | Total: $" + String.format("%.2f", total);
    }
}

public class CustomThreadExample {

    private static Map<String, Product> inventory = Map.of(
        "Laptop", new Product("Laptop", 1200.00, 5),
        "Mouse", new Product("Mouse", 25.00, 50),
        "Keyboard", new Product("Keyboard", 75.00, 30),
        "Monitor", new Product("Monitor", 400.00, 10),
        "Headphones", new Product("Headphones", 150.00, 20)
    );

    public static synchronized OrderConfirmation processOrder(Order order) throws InterruptedException {
        Thread.sleep(1000);

        Product product = inventory.get(order.productName);

        if (product == null) {
            return new OrderConfirmation(order.orderId, "Producto no encontrado", 0.0);
        }

        if (product.stock >= order.quantity) {
            product.stock -= order.quantity;
            double total = product.price * order.quantity;
            return new OrderConfirmation(order.orderId, "PROCESADO", total);
        } else {
            return new OrderConfirmation(order.orderId, "Sin stock suficiente", 0.0);
        }
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
            new Order(1, "Laptop", 2),
            new Order(2, "Mouse", 10),
            new Order(3, "Keyboard", 5),
            new Order(4, "Monitor", 3),
            new Order(5, "Headphones", 8),
            new Order(6, "Laptop", 4),
            new Order(7, "Mouse", 15)
        );

        ExecutorService executor = Executors.newFixedThreadPool(3);

        List<Callable<OrderConfirmation>> tasks = new ArrayList<>();
        for (Order order : orders) {
            tasks.add(() -> processOrder(order));
        }

        System.out.println("=== Iniciando procesamiento de " + orders.size() + " pedidos ===\n");

        try {
            List<Future<OrderConfirmation>> results = executor.invokeAll(tasks);
            double totalRevenue = 0;
            int processedCount = 0;

            for (Future<OrderConfirmation> future : results) {
                OrderConfirmation confirmation = future.get();
                System.out.println(confirmation);
                if (confirmation.status.equals("PROCESADO")) {
                    totalRevenue += confirmation.total;
                    processedCount++;
                }
            }

            System.out.println("\n=== Resumen ===");
            System.out.println("Pedidos procesados: " + processedCount + "/" + orders.size());
            System.out.println("Ingresos totales: $" + String.format("%.2f", totalRevenue));

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }

        System.out.println("\n=== Inventario Final ===");
        inventory.values().forEach(System.out::println);
    }
}
