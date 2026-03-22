package com.cognizant.payment;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PaymentRepositoryImplTest — Integration tests for PaymentRepositoryImpl
 *
 * REQUIREMENT: MySQL running. An order must exist in the DB.
 *              Run integration tests in order: Order first, then Payment.
 */
@DisplayName("PaymentRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PaymentRepositoryImplTest {

    private static PaymentRepository paymentRepository;
    private static Connection        connection;
    private static Long              testPaymentId;

    // Use an order ID that was created by OrderRepositoryImplTest
    // Or update this to a known order ID in your DB
    private static final Long TEST_ORDER_ID = 1L;
    private static final Long TEST_USER_ID  = 3L;

    @BeforeAll
    static void setUpAll() {
        connection         = DBConnection.getInstance().getConnection();
        paymentRepository  = new PaymentRepositoryImpl(connection);
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("save() — creates payment record and returns with ID")
    void testSavePayment() {
        Payment payment = new Payment.Builder()
                .orderId(TEST_ORDER_ID)
                .userId(TEST_USER_ID)
                .amount(BigDecimal.valueOf(79999))
                .paymentMethod(PaymentMethod.UPI)
                .status(PaymentStatus.SUCCESS)
                .transactionRef("UTR" + System.currentTimeMillis())
                .paidAt(LocalDateTime.now())
                .build();

        Payment saved = paymentRepository.save(payment);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals(PaymentStatus.SUCCESS, saved.getStatus());
        assertEquals(PaymentMethod.UPI, saved.getPaymentMethod());

        testPaymentId = saved.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("findById() — returns payment by ID")
    void testFindById() {
        assertNotNull(testPaymentId);
        Optional<Payment> result = paymentRepository.findById(testPaymentId);
        assertTrue(result.isPresent());
        assertEquals(testPaymentId, result.get().getId());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("findByOrderId() — returns payment for order")
    void testFindByOrderId() {
        Optional<Payment> result = paymentRepository.findByOrderId(TEST_ORDER_ID);
        assertTrue(result.isPresent());
        assertEquals(TEST_ORDER_ID, result.get().getOrderId());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("findByUserId() — returns payment list for user")
    void testFindByUserId() {
        List<Payment> payments = paymentRepository.findByUserId(TEST_USER_ID);
        assertNotNull(payments);
        assertFalse(payments.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("updateStatus() — correctly updates payment status")
    void testUpdateStatus() {
        assertNotNull(testPaymentId);
        paymentRepository.updateStatus(testPaymentId, PaymentStatus.REFUNDED);

        Optional<Payment> updated = paymentRepository.findById(testPaymentId);
        assertTrue(updated.isPresent());
        assertEquals(PaymentStatus.REFUNDED, updated.get().getStatus());
    }
}
