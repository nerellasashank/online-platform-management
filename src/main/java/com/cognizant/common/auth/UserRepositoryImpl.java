package com.cognizant.common.auth;

import com.cognizant.common.db.DBConnection;
import com.cognizant.common.exception.AppException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * UserRepositoryImpl — JDBC implementation of UserRepository
 *
 * ALL SQL lives here. AuthServiceImpl never touches SQL.
 * This is the Repository pattern in action.
 *
 * V2 MIGRATION:
 *   Create UserRepositoryJpaImpl implements UserRepository
 *   with @Repository annotation and JPA EntityManager.
 *   Delete this file. AuthServiceImpl stays identical.
 */
public class UserRepositoryImpl implements UserRepository {

    private final Connection connection;

    public UserRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                Long generatedId = keys.getLong(1);
                return new User.Builder()
                        .id(generatedId)
                        .name(user.getName())
                        .email(user.getEmail())
                        .passwordHash(user.getPasswordHash())
                        .role(user.getRole())
                        .build();
            }
            throw new AppException("User save failed — no ID generated");

        } catch (SQLException e) {
            throw new AppException("Failed to save user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, name, email, password_hash, role, is_active, created_at " +
                     "FROM users WHERE email = ? AND is_active = true";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find user by email: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, name, email, password_hash, role, is_active, created_at " +
                     "FROM users WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find user by id: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
            return false;
        } catch (SQLException e) {
            throw new AppException("Failed to check email existence: " + e.getMessage(), e);
        }
    }

    // ── Row Mapper ────────────────────────────────────────────────────
    private User mapRow(ResultSet rs) throws SQLException {
        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null
                ? createdTs.toLocalDateTime() : LocalDateTime.now();

        return new User.Builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .passwordHash(rs.getString("password_hash"))
                .role(Role.valueOf(rs.getString("role")))
                .isActive(rs.getBoolean("is_active"))
                .createdAt(createdAt)
                .build();
    }
}
