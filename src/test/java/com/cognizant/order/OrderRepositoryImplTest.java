package com.cognizant.order;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * OrderRepositoryImplTest — Integration tests for OrderRepositoryImpl
 *
 * REQUIREMENT: MySQL running with online_shopping_db loaded.
 *              User ID 3 must exist (run 03_users.sql first).
 */
@DisplayName("OrderRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderRepositoryImplTest {

    private static OrderRepository orderRepository;
    private static Connection      connection;
    private static Long            testOrderId;

    private static final Long TEST_USER_ID = 3L;

    @BeforeAll
    static void setUpAll() {
        connection       = DBConnection.getInstance().getConnection();
        orderRepository  = new OrderRepositoryImpl(connection);
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("save() — creates order and returns with generated ID")
    void testSaveOrder() {
        OrderItem item = new OrderItem.Builder()
                .productId(1L).productName("Samsung Galaxy S24")
                .quantity(1).unitPrice(BigDecimal.valueOf(79999)).build();

        Order order = new Order.Builder()
                .userId(TEST_USER_ID)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(79999))
                .shippingAddress("123 Test Street, Hyderabad")
                .items(List.of(item))
                .build();

        Order saved = orderRepository.save(order);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);
        assertEquals(OrderStatus.PENDING, saved.getStatus());
        assertEquals(TEST_USER_ID, saved.getUserId());

        testOrderId = saved.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("findById() — returns order with items")
    void testFindById() {
        assertNotNull(testOrderId);
        Optional<Order> result = orderRepository.findById(testOrderId);

        assertTrue(result.isPresent());
        assertEquals(testOrderId, result.get().getId());
        assertFalse(result.get().getItems().isEmpty(),
            "Order should have at least one item");
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("findByUserId() — returns orders for user")
    void testFindByUserId() {
        List<Order> orders = orderRepository.findByUserId(TEST_USER_ID);
        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("updateStatus() — correctly updates order status")
    void testUpdateStatus() {
        assertNotNull(testOrderId);
        orderRepository.updateStatus(testOrderId, OrderStatus.CONFIRMED);

        Optional<Order> updated = orderRepository.findById(testOrderId);
        assertTrue(updated.isPresent());
        assertEquals(OrderStatus.CONFIRMED, updated.get().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("findAll() — returns all orders in system")
    void testFindAll() {
        List<Order> all = orderRepository.findAll();
        assertNotNull(all);
        assertFalse(all.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("findItemsByOrderId() — returns correct items for order")
    void testFindItemsByOrderId() {
        assertNotNull(testOrderId);
        List<OrderItem> items = orderRepository.findItemsByOrderId(testOrderId);
        assertNotNull(items);
        assertFalse(items.isEmpty());
        assertEquals(1L, items.get(0).getProductId());
    }
}
