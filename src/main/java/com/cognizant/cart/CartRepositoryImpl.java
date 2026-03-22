package com.cognizant.cart;

import com.cognizant.common.exception.AppException;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartRepositoryImpl implements CartRepository {

    private final Connection connection;

    public CartRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Cart getOrCreateCart(Long userId) {
        // Try to find existing cart
        String findSql = "SELECT id FROM carts WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(findSql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Long cartId = rs.getLong("id");
                return buildCart(cartId, userId);
            }
        } catch (SQLException e) {
            throw new AppException("Failed to find cart: " + e.getMessage(), e);
        }

        // Create new cart
        String createSql = "INSERT INTO carts (user_id) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(
                createSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return buildCart(keys.getLong(1), userId);
            }
            throw new AppException("Cart creation failed");
        } catch (SQLException e) {
            throw new AppException("Failed to create cart: " + e.getMessage(), e);
        }
    }

    @Override
    public Cart findByUserId(Long userId) {
        return getOrCreateCart(userId);
    }

    @Override
    public void addItem(Long cartId, CartItem item) {
        String sql = "INSERT INTO cart_items (cart_id, product_id, quantity, unit_price) " +
                     "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to add cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateItemQuantity(Long cartId, Long productId, int newQty) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE cart_id = ? AND product_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setLong(2, cartId);
            ps.setLong(3, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to update cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeItem(Long cartId, Long productId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ? AND product_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ps.setLong(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to remove cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearCart(Long cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to clear cart: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean itemExists(Long cartId, Long productId) {
        String sql = "SELECT COUNT(*) FROM cart_items WHERE cart_id = ? AND product_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ps.setLong(2, productId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new AppException("Failed to check cart item: " + e.getMessage(), e);
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────

    private Cart buildCart(Long cartId, Long userId) {
        List<CartItem> items = loadItems(cartId);
        return new Cart.Builder().id(cartId).userId(userId).items(items).build();
    }

    private List<CartItem> loadItems(Long cartId) {
        String sql = "SELECT ci.*, p.name AS product_name " +
                     "FROM cart_items ci JOIN products p ON ci.product_id = p.id " +
                     "WHERE ci.cart_id = ?";
        List<CartItem> items = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new CartItem.Builder()
                        .id(rs.getLong("id"))
                        .cartId(cartId)
                        .productId(rs.getLong("product_id"))
                        .productName(rs.getString("product_name"))
                        .quantity(rs.getInt("quantity"))
                        .unitPrice(rs.getBigDecimal("unit_price"))
                        .build());
            }
        } catch (SQLException e) {
            throw new AppException("Failed to load cart items: " + e.getMessage(), e);
        }
        return items;
    }
}
