package com.cognizant.product;

import com.cognizant.common.exception.AppException;
import com.cognizant.common.exception.NotFoundException;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ProductRepositoryImpl — JDBC implementation of ProductRepository
 *
 * ALL SQL for the product domain lives here.
 * ProductServiceImpl never writes SQL — it calls this class via the interface.
 *
 * V2 MIGRATION:
 *   Create ProductRepositoryJpaImpl implements ProductRepository.
 *   Delete this file. ProductServiceImpl is untouched.
 */
public class ProductRepositoryImpl implements ProductRepository {

    private final Connection connection;

    public ProductRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    // ── Product CRUD ──────────────────────────────────────────────────

    @Override
    public Product save(Product p) {
        String sql = "INSERT INTO products " +
                     "(category_id, name, description, price, stock_qty, image_url) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStockQty());
            ps.setString(6, p.getImageUrl());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return findById(keys.getLong(1))
                        .orElseThrow(() -> new AppException("Product save failed"));
            }
            throw new AppException("Product save failed — no ID returned");

        } catch (SQLException e) {
            throw new AppException("Failed to save product: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT p.*, c.name AS category_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.id = ? AND p.is_active = true";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapProductRow(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find product: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT p.*, c.name AS category_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.is_active = true ORDER BY p.id";
        return executeQuery(sql);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        String sql = "SELECT p.*, c.name AS category_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.category_id = ? AND p.is_active = true ORDER BY p.name";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            return mapList(ps.executeQuery());
        } catch (SQLException e) {
            throw new AppException("Failed to find products by category: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> searchByName(String keyword) {
        String sql = "SELECT p.*, c.name AS category_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.name LIKE ? AND p.is_active = true ORDER BY p.name";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            return mapList(ps.executeQuery());
        } catch (SQLException e) {
            throw new AppException("Failed to search products: " + e.getMessage(), e);
        }
    }

    @Override
    public Product update(Product p) {
        String sql = "UPDATE products SET category_id=?, name=?, description=?, " +
                     "price=?, stock_qty=?, image_url=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStockQty());
            ps.setString(6, p.getImageUrl());
            ps.setLong(7, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Product not found: " + p.getId());
            return findById(p.getId()).orElseThrow();
        } catch (SQLException e) {
            throw new AppException("Failed to update product: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        // Soft delete — set is_active = false
        String sql = "UPDATE products SET is_active = false WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to delete product: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM products WHERE id = ? AND is_active = true";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new AppException("Failed to check product existence: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStock(Long productId, int newQty) {
        String sql = "UPDATE products SET stock_qty = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setLong(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Failed to update stock: " + e.getMessage(), e);
        }
    }

    // ── Category operations ───────────────────────────────────────────

    @Override
    public List<Category> findAllCategories() {
        String sql = "SELECT * FROM categories WHERE is_active = true ORDER BY name";
        List<Category> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Category.Builder()
                        .id(rs.getLong("id"))
                        .name(rs.getString("name"))
                        .description(rs.getString("description"))
                        .isActive(rs.getBoolean("is_active"))
                        .build());
            }
        } catch (SQLException e) {
            throw new AppException("Failed to load categories: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Category> findCategoryById(Long id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(new Category.Builder()
                        .id(rs.getLong("id"))
                        .name(rs.getString("name"))
                        .description(rs.getString("description"))
                        .isActive(rs.getBoolean("is_active"))
                        .build());
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AppException("Failed to find category: " + e.getMessage(), e);
        }
    }

    @Override
    public Category saveCategory(Category c) {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return findCategoryById(keys.getLong(1)).orElseThrow();
            }
            throw new AppException("Category save failed");
        } catch (SQLException e) {
            throw new AppException("Failed to save category: " + e.getMessage(), e);
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────

    private List<Product> executeQuery(String sql) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            return mapList(ps.executeQuery());
        } catch (SQLException e) {
            throw new AppException("Query failed: " + e.getMessage(), e);
        }
    }

    private List<Product> mapList(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) list.add(mapProductRow(rs));
        return list;
    }

    private Product mapProductRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Product.Builder()
                .id(rs.getLong("id"))
                .categoryId(rs.getLong("category_id"))
                .categoryName(rs.getString("category_name"))
                .name(rs.getString("name"))
                .description(rs.getString("description"))
                .price(rs.getBigDecimal("price"))
                .stockQty(rs.getInt("stock_qty"))
                .imageUrl(rs.getString("image_url"))
                .isActive(rs.getBoolean("is_active"))
                .createdAt(ts != null ? ts.toLocalDateTime() : LocalDateTime.now())
                .build();
    }
}
