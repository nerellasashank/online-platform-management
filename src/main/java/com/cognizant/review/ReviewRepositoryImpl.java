package com.cognizant.review;

import com.cognizant.common.exception.AppException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ReviewRepositoryImpl — JDBC implementation of ReviewRepository
 */
public class ReviewRepositoryImpl implements ReviewRepository {

    private final Connection connection;

    public ReviewRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Review save(Review r) {
        String sql = "INSERT INTO reviews " +
                     "(product_id, user_id, order_id, rating, comment) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getProductId());
            ps.setLong(2, r.getUserId());
            ps.setLong(3, r.getOrderId());
            ps.setInt(4, r.getRating());
            ps.setString(5, r.getComment());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return findById(keys.getLong(1))
                        .orElseThrow(() -> new AppException("Review save failed"));
            }
            throw new AppException("Review save failed — no ID generated");
        } catch (SQLException e) {
            throw new AppException("Failed to save review: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Review> findByProductId(Long productId) {
        String sql = "SELECT r.*, p.name AS product_name, u.name AS user_name " +
                     "FROM reviews r " +
                     "JOIN products p ON r.product_id = p.id " +
                     "JOIN users u    ON r.user_id    = u.id " +
                     "WHERE r.product_id = ? ORDER BY r.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new AppException("Failed to load reviews: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Review> findByUserId(Long userId) {
        String sql = "SELECT r.*, p.name AS product_name, u.name AS user_name " +
                     "FROM reviews r " +
                     "JOIN products p ON r.product_id = p.id " +
                     "JOIN users u    ON r.user_id    = u.id " +
                     "WHERE r.user_id = ? ORDER BY r.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new AppException("Failed to load user reviews: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Review> findByUserAndProductAndOrder(
            Long userId, Long productId, Long orderId) {
        String sql = "SELECT r.*, p.name AS product_name, u.name AS user_name " +
                     "FROM reviews r " +
                     "JOIN products p ON r.product_id = p.id " +
                     "JOIN users u    ON r.user_id    = u.id " +
                     "WHERE r.user_id = ? AND r.product_id = ? AND r.order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.setLong(3, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find review: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByUserAndProductAndOrder(
            Long userId, Long productId, Long orderId) {
        String sql = "SELECT COUNT(*) FROM reviews " +
                     "WHERE user_id = ? AND product_id = ? AND order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.setLong(3, orderId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new AppException("Failed to check review existence: " + e.getMessage(), e);
        }
    }

    @Override
    public double getAverageRating(Long productId) {
        String sql = "SELECT AVG(rating) FROM reviews WHERE product_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
            return 0.0;
        } catch (SQLException e) {
            throw new AppException("Failed to get average rating: " + e.getMessage(), e);
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────

    private Optional<Review> findById(Long id) {
        String sql = "SELECT r.*, p.name AS product_name, u.name AS user_name " +
                     "FROM reviews r " +
                     "JOIN products p ON r.product_id = p.id " +
                     "JOIN users u    ON r.user_id    = u.id " +
                     "WHERE r.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find review by id: " + e.getMessage(), e);
        }
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Review.Builder()
                .id(rs.getLong("id"))
                .productId(rs.getLong("product_id"))
                .userId(rs.getLong("user_id"))
                .orderId(rs.getLong("order_id"))
                .rating(rs.getInt("rating"))
                .comment(rs.getString("comment"))
                .createdAt(ts != null ? ts.toLocalDateTime() : LocalDateTime.now())
                .productName(rs.getString("product_name"))
                .userName(rs.getString("user_name"))
                .build();
    }
}
