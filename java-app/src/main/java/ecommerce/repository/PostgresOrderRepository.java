package ecommerce.repository;

import ecommerce.model.Order;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PostgresOrderRepository implements OrderRepository {
    private final String url;
    private final String user;
    private final String password;

    public PostgresOrderRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("customer_name"),
                rs.getString("product"),
                rs.getDouble("total_price")
        );
    }

    @Override
    public Order create(Order order) {
        String sql = "INSERT INTO orders (customer_name, product, total_price) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getCustomerName());
            ps.setString(2, order.getProduct());
            ps.setDouble(3, order.getTotalPrice());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
            return order;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL create error: " + e.getMessage(), e);
        }
    }

    @Override
    public Order getById(int id) {
        String sql = "SELECT id, customer_name, product, total_price FROM orders WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL getById error: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> getAll() {
        String sql = "SELECT id, customer_name, product, total_price FROM orders ORDER BY id";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL getAll error: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Order order) {
        String sql = "UPDATE orders SET customer_name = ?, product = ?, total_price = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, order.getCustomerName());
            ps.setString(2, order.getProduct());
            ps.setDouble(3, order.getTotalPrice());
            ps.setInt(4, order.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL update error: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL delete error: " + e.getMessage(), e);
        }
    }
}