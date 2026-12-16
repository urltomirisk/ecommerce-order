package ecommerce;

import ecommerce.model.Order;
import ecommerce.repository.MongoOrderRepository;
import ecommerce.repository.OrderRepository;
import ecommerce.repository.PostgresOrderRepository;
import ecommerce.service.OrderService;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String POSTGRES_URL = "jdbc:postgresql://localhost:54321/ecommerce_db";
    private static final String POSTGRES_USER = "postgres";
    private static final String POSTGRES_PASSWORD = "54321";

    private static final String MONGO_URI = "mongodb+srv://toma:54321@cluster0.e4xcrjm.mongodb.net/";
    private static final String MONGO_DATABASE = "ecommerce_db";
    private static final String MONGO_COLLECTION = "orders";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Select database:");
        System.out.println("1. PostgreSQL");
        System.out.println("2. MongoDB");
        System.out.print("Your choice: ");
        String dbChoice = scanner.nextLine().trim();

        OrderRepository repository;
        if (dbChoice.equals("2")) {
            repository = new MongoOrderRepository(MONGO_URI, MONGO_DATABASE, MONGO_COLLECTION);
            System.out.println("Using MongoDB");
        } else {
            repository = new PostgresOrderRepository(POSTGRES_URL, POSTGRES_USER, POSTGRES_PASSWORD);
            System.out.println("Using PostgreSQL");
        }

        OrderService service = new OrderService(repository);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Customer name: ");
                        String name = scanner.nextLine();
                        System.out.print("Product: ");
                        String product = scanner.nextLine();
                        System.out.print("Total price: ");
                        double price = Double.parseDouble(scanner.nextLine().trim());
                        Order created = service.createOrder(name, product, price);
                        System.out.println("Created: " + created);
                    }
                    case "2" -> {
                        List<Order> orders = service.getAllOrders();
                        if (orders.isEmpty()) {
                            System.out.println("No orders found");
                        }
                        for (Order order : orders) {
                            System.out.println(order);
                        }
                    }
                    case "3" -> {
                        System.out.print("Order id: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        Order order = service.getOrder(id);
                        System.out.println(order == null ? "Order not found" : order);
                    }
                    case "4" -> {
                        System.out.print("Order id: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New customer name: ");
                        String name = scanner.nextLine();
                        System.out.print("New product: ");
                        String product = scanner.nextLine();
                        System.out.print("New total price: ");
                        double price = Double.parseDouble(scanner.nextLine().trim());
                        boolean updated = service.updateOrder(id, name, product, price);
                        System.out.println(updated ? "Order updated" : "Order not found");
                    }
                    case "5" -> {
                        System.out.print("Order id: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        boolean deleted = service.deleteOrder(id);
                        System.out.println(deleted ? "Order deleted" : "Order not found");
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            } catch (IllegalArgumentException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye");
        scanner.close();
        System.exit(0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Order Management ===");
        System.out.println("1. Create order");
        System.out.println("2. List all orders");
        System.out.println("3. Find order by id");
        System.out.println("4. Update order");
        System.out.println("5. Delete order");
        System.out.println("0. Exit");
        System.out.print("Your choice: ");
    }
}