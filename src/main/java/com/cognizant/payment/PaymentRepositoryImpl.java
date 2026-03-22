package com.cognizant.payment;

import com.cognizant.common.exception.AppException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PaymentRepositoryImpl — JDBC implementation of PaymentRepository
 */
public class PaymentRepositoryImpl implements PaymentRepository {

    private final Connection connection;

    public PaymentRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Payment save(Payment p) {
        String sql = "INSERT INTO payments " +
                "(order_id, user_id, amount, payment_method, status, transaction_ref, paid_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getOrderId());
            ps.setLong(2, p.getUserId());
            ps.setBigDecimal(3, p.getAmount());
            ps.setString(4, p.getPaymentMethod().name());
            ps.setString(5, p.getStatus().name());
            ps.setString(6, p.getTransactionRef());
            ps.setTimestamp(7, p.getPaidAt() != null
                    ? Timestamp.valueOf(p.getPaidAt()) : null);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return findById(keys.getLong(1))
                        .orElseThrow(() -> new AppException("Payment save failed"));
            }
            throw new AppException("Payment save failed — no ID generated");

        } catch (SQLException e) {
            throw new AppException("Failed to save payment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find payment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find payment by order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Payment> findByUserId(Long userId) {
        String sql = "SELECT * FROM payments WHERE user_id = ? ORDER BY created_at DESC";
        List<Payment> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new AppException("Failed to find payments by user: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void updateStatus(Long paymentId, PaymentStatus status) {
        String sql = "UPDATE payments SET status = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, paymentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to update payment status: " + e.getMessage(), e);
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Timestamp paidTs    = rs.getTimestamp("paid_at");
        Timestamp createdTs = rs.getTimestamp("created_at");
        return new Payment.Builder()
                .id(rs.getLong("id"))
                .orderId(rs.getLong("order_id"))
                .userId(rs.getLong("user_id"))
                .amount(rs.getBigDecimal("amount"))
                .paymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")))
                .status(PaymentStatus.valueOf(rs.getString("status")))
                .transactionRef(rs.getString("transaction_ref"))
                .paidAt(paidTs != null ? paidTs.toLocalDateTime() : null)
                .createdAt(createdTs != null ? createdTs.toLocalDateTime() : LocalDateTime.now())
                .build();
    }
}
