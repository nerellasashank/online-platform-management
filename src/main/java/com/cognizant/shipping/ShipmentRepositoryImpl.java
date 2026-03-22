package com.cognizant.shipping;

import com.cognizant.common.exception.AppException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShipmentRepositoryImpl implements ShipmentRepository {

    private final Connection connection;

    public ShipmentRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Shipment save(Shipment s) {
        String sql = "INSERT INTO shipments " +
                "(order_id, user_id, status, tracking_number, carrier, shipping_address) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getOrderId());
            ps.setLong(2, s.getUserId());
            ps.setString(3, s.getStatus().name());
            ps.setString(4, s.getTrackingNumber());
            ps.setString(5, s.getCarrier());
            ps.setString(6, s.getShippingAddress());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return findById(keys.getLong(1)).orElseThrow();
            throw new AppException("Shipment save failed");
        } catch (SQLException e) {
            throw new AppException("Failed to save shipment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Shipment> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM shipments WHERE order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find shipment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Shipment> findById(Long id) {
        String sql = "SELECT * FROM shipments WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find shipment: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Shipment> findByUserId(Long userId) {
        String sql = "SELECT * FROM shipments WHERE user_id = ? ORDER BY created_at DESC";
        List<Shipment> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new AppException("Failed to load shipments: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void updateStatus(Long shipmentId, ShipmentStatus status) {
        String sql;
        if (status == ShipmentStatus.DELIVERED) {
            sql = "UPDATE shipments SET status = ?, delivered_at = NOW() WHERE id = ?";
        } else if (status == ShipmentStatus.DISPATCHED) {
            sql = "UPDATE shipments SET status = ?, dispatched_at = NOW() WHERE id = ?";
        } else {
            sql = "UPDATE shipments SET status = ? WHERE id = ?";
        }
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, shipmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to update shipment status: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateTracking(Long shipmentId, String trackingNumber, String carrier) {
        String sql = "UPDATE shipments SET tracking_number = ?, carrier = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, trackingNumber);
            ps.setString(2, carrier);
            ps.setLong(3, shipmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to update tracking: " + e.getMessage(), e);
        }
    }

    private Shipment mapRow(ResultSet rs) throws SQLException {
        return new Shipment.Builder()
                .id(rs.getLong("id"))
                .orderId(rs.getLong("order_id"))
                .userId(rs.getLong("user_id"))
                .status(ShipmentStatus.valueOf(rs.getString("status")))
                .trackingNumber(rs.getString("tracking_number"))
                .carrier(rs.getString("carrier"))
                .shippingAddress(rs.getString("shipping_address"))
                .dispatchedAt(toLocalDateTime(rs.getTimestamp("dispatched_at")))
                .deliveredAt(toLocalDateTime(rs.getTimestamp("delivered_at")))
                .createdAt(toLocalDateTime(rs.getTimestamp("created_at")))
                .build();
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }
}
