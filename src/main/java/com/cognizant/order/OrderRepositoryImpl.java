package com.cognizant.order;

import com.cognizant.common.exception.AppException;
import com.cognizant.common.exception.NotFoundException;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * OrderRepositoryImpl — JDBC implementation of OrderRepository
 *
 * ALL SQL for the order domain lives here.
 * OrderServiceImpl never writes SQL — only calls this via interface.
 *
 * V2 MIGRATION:
 *   Create OrderRepositoryJpaImpl implements OrderRepository.
 *   Delete this file. OrderServiceImpl is untouched.
 */
public class OrderRepositoryImpl implements OrderRepository {

    private final Connection connection;

    public OrderRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Order save(Order order) {
        String sql = "INSERT INTO orders (user_id, status, total_amount, shipping_address) " +
                     "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, order.getUserId());
            ps.setString(2, order.getStatus().name());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getShippingAddress());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                Long generatedId = keys.getLong(1);
                // Save order items
                if (order.getItems() != null && !order.getItems().isEmpty()) {
                    saveOrderItems(generatedId, order.getItems());
                }
                return findById(generatedId)
                        .orElseThrow(() -> new AppException("Order save failed"));
            }
            throw new AppException("Order save failed — no ID generated");

        } catch (SQLException e) {
            throw new AppException("Failed to save order: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Order> findById(Long id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order order = mapRow(rs);
                List<OrderItem> items = findItemsByOrderId(id);
                return Optional.of(new Order.Builder()
                        .id(order.getId())
                        .userId(order.getUserId())
                        .status(order.getStatus())
                        .totalAmount(order.getTotalAmount())
                        .shippingAddress(order.getShippingAddress())
                        .items(items)
                        .createdAt(order.getCreatedAt())
                        .updatedAt(order.getUpdatedAt())
                        .build());
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Order o = mapRow(rs);
                List<OrderItem> items = findItemsByOrderId(o.getId());
                orders.add(new Order.Builder()
                        .id(o.getId()).userId(o.getUserId()).status(o.getStatus())
                        .totalAmount(o.getTotalAmount()).shippingAddress(o.getShippingAddress())
                        .items(items).createdAt(o.getCreatedAt()).updatedAt(o.getUpdatedAt())
                        .build());
            }
        } catch (SQLException e) {
            throw new AppException("Failed to find orders by user: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Failed to fetch all orders: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public void updateStatus(Long orderId, OrderStatus newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, orderId);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Order not found: " + orderId);
        } catch (SQLException e) {
            throw new AppException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new OrderItem.Builder()
                        .id(rs.getLong("id"))
                        .orderId(orderId)
                        .productId(rs.getLong("product_id"))
                        .productName(rs.getString("product_name"))
                        .quantity(rs.getInt("quantity"))
                        .unitPrice(rs.getBigDecimal("unit_price"))
                        .build());
            }
        } catch (SQLException e) {
            throw new AppException("Failed to load order items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public void saveOrderItems(Long orderId, List<OrderItem> items) {
        String sql = "INSERT INTO order_items " +
                     "(order_id, product_id, product_name, quantity, unit_price, total_price) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setLong(1, orderId);
                ps.setLong(2, item.getProductId());
                ps.setString(3, item.getProductName());
                ps.setInt(4, item.getQuantity());
                ps.setBigDecimal(5, item.getUnitPrice());
                ps.setBigDecimal(6, item.getTotalPrice());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new AppException("Failed to save order items: " + e.getMessage(), e);
        }
    }

    // ── Row Mapper ────────────────────────────────────────────────────
    private Order mapRow(ResultSet rs) throws SQLException {
        Timestamp createdTs = rs.getTimestamp("created_at");
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        return new Order.Builder()
                .id(rs.getLong("id"))
                .userId(rs.getLong("user_id"))
                .status(OrderStatus.valueOf(rs.getString("status")))
                .totalAmount(rs.getBigDecimal("total_amount"))
                .shippingAddress(rs.getString("shipping_address"))
                .createdAt(createdTs != null ? createdTs.toLocalDateTime() : LocalDateTime.now())
                .updatedAt(updatedTs != null ? updatedTs.toLocalDateTime() : LocalDateTime.now())
                .build();
    }
}
