package ecommerce.repository;

import ecommerce.model.Order;

import java.util.List;

public interface OrderRepository {
    Order create(Order order);

    Order getById(int id);

    List<Order> getAll();

    boolean update(Order order);

    boolean delete(int id);
}