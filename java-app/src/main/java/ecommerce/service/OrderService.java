package ecommerce.service;

import ecommerce.model.Order;
import ecommerce.repository.OrderRepository;

import java.util.List;

public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order createOrder(String customerName, String product, double totalPrice) {
        validate(customerName, product, totalPrice);
        return repository.create(new Order(0, customerName.trim(), product.trim(), totalPrice));
    }

    public Order getOrder(int id) {
        return repository.getById(id);
    }

    public List<Order> getAllOrders() {
        return repository.getAll();
    }

    public boolean updateOrder(int id, String customerName, String product, double totalPrice) {
        validate(customerName, product, totalPrice);
        return repository.update(new Order(id, customerName.trim(), product.trim(), totalPrice));
    }

    public boolean deleteOrder(int id) {
        return repository.delete(id);
    }

    private void validate(String customerName, String product, double totalPrice) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be empty");
        }
        if (product == null || product.isBlank()) {
            throw new IllegalArgumentException("Product must not be empty");
        }
        if (totalPrice < 0) {
            throw new IllegalArgumentException("Total price must not be negative");
        }
    }
}