package com.cognizant.common.db;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * TransactionManager
 *
 * WHY THIS EXISTS:
 *   Some operations span multiple SQL statements that must all
 *   succeed or all fail together. Example: placing an order requires
 *   inserting into `orders`, inserting into `order_items`, and
 *   decrementing `products.stock_qty`. If any step fails, all must
 *   roll back.
 *
 * HOW TO USE in a Service:
 *
 *   Connection conn = DBConnection.getInstance().getConnection();
 *   TransactionManager.beginTransaction(conn);
 *   try {
 *       orderRepo.save(order);
 *       orderItemRepo.saveAll(items);
 *       productRepo.decrementStock(productId, qty);
 *       TransactionManager.commit(conn);
 *   } catch (Exception e) {
 *       TransactionManager.rollback(conn);
 *       throw new AppException("Order placement failed: " + e.getMessage());
 *   } finally {
 *       TransactionManager.restoreAutoCommit(conn);
 *   }
 *
 * V2 MIGRATION NOTE:
 *   In V2 (Spring Boot), this class is deleted.
 *   Transactions are managed by @Transactional on ServiceImpl methods.
 */
public class TransactionManager {

    // Utility class — no instances needed
    private TransactionManager() {}

    /**
     * Starts a transaction by disabling auto-commit.
     * All SQL after this runs in one atomic unit.
     */
    public static void beginTransaction(Connection conn) {
        try {
            conn.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException(
                "[TransactionManager] Failed to begin transaction: " + e.getMessage(), e
            );
        }
    }

    /**
     * Commits all SQL statements in the current transaction.
     * Call this only when all operations in the unit have succeeded.
     */
    public static void commit(Connection conn) {
        try {
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException(
                "[TransactionManager] Commit failed: " + e.getMessage(), e
            );
        }
    }

    /**
     * Rolls back all SQL statements in the current transaction.
     * Call this in the catch block when any operation fails.
     */
    public static void rollback(Connection conn) {
        try {
            if (conn != null) {
                conn.rollback();
                System.err.println("[TransactionManager] Transaction rolled back.");
            }
        } catch (SQLException e) {
            System.err.println(
                "[TransactionManager] Rollback failed: " + e.getMessage()
            );
        }
    }

    /**
     * Restores auto-commit mode after a transaction block.
     * Always call this in the finally block.
     */
    public static void restoreAutoCommit(Connection conn) {
        try {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println(
                "[TransactionManager] Failed to restore auto-commit: " + e.getMessage()
            );
        }
    }
}
