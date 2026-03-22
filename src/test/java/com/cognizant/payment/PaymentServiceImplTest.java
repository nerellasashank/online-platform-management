package com.cognizant.payment;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.EventBus;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.Order;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PaymentServiceImplTest — Unit tests for PaymentServiceImpl
 *
 * Tests: successful payment, wrong order owner, already paid, non-pending order
 * Uses Mockito — no DB needed
 */
@DisplayName("PaymentServiceImpl Tests")
class PaymentServiceImplTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private OrderRepository   orderRepository;

    private PaymentService paymentService;
    private AutoCloseable  mocks;

    private static final User USER = new User.Builder()
            .id(1L).name("Customer").email("c@test.com")
            .passwordHash("hash").role(Role.USER).build();

    private static final Order PENDING_ORDER = new Order.Builder()
            .id(10L).userId(1L).status(OrderStatus.PENDING)
            .totalAmount(BigDecimal.valueOf(5000))
            .shippingAddress("123 Street").build();

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        paymentService = new PaymentServiceImpl(paymentRepository, orderRepository);
        Session.getInstance().setCurrentUser(USER);
        EventBus.getInstance().clearAll();
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        EventBus.getInstance().clearAll();
        mocks.close();
    }

    @Test
    @DisplayName("processPayment() — COD payment succeeds for PENDING order")
    void testProcessPaymentCODSuccess() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(PENDING_ORDER));
        when(paymentRepository.findByOrderId(10L)).thenReturn(Optional.empty());

        Payment saved = new Payment.Builder()
                .id(1L).orderId(10L).userId(1L)
                .amount(BigDecimal.valueOf(5000))
                .paymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .status(PaymentStatus.SUCCESS)
                .transactionRef("COD-123").build();

        when(paymentRepository.save(any())).thenReturn(saved);

        Payment result = paymentService.processPayment(10L, PaymentMethod.CASH_ON_DELIVERY);

        assertNotNull(result);
        assertEquals(PaymentStatus.SUCCESS, result.getStatus());
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, result.getPaymentMethod());
        verify(paymentRepository).save(any());
    }

    @Test
    @DisplayName("processPayment() — throws ValidationException if order belongs to another user")
    void testProcessPaymentWrongUser() {
        Order otherUserOrder = new Order.Builder()
                .id(10L).userId(99L).status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(5000))
                .shippingAddress("addr").build();

        when(orderRepository.findById(10L)).thenReturn(Optional.of(otherUserOrder));

        assertThrows(ValidationException.class,
            () -> paymentService.processPayment(10L, PaymentMethod.UPI),
            "Should not allow payment for another user's order"
        );
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("processPayment() — throws ValidationException if already paid")
    void testProcessPaymentAlreadyPaid() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(PENDING_ORDER));

        Payment existingPayment = new Payment.Builder()
                .id(1L).orderId(10L).userId(1L)
                .amount(BigDecimal.valueOf(5000))
                .paymentMethod(PaymentMethod.UPI)
                .status(PaymentStatus.SUCCESS)
                .transactionRef("UTR123").build();

        when(paymentRepository.findByOrderId(10L))
            .thenReturn(Optional.of(existingPayment));

        assertThrows(ValidationException.class,
            () -> paymentService.processPayment(10L, PaymentMethod.UPI),
            "Should not allow duplicate payment"
        );
    }

    @Test
    @DisplayName("processPayment() — throws ValidationException for non-PENDING order")
    void testProcessPaymentNonPendingOrder() {
        Order confirmedOrder = new Order.Builder()
                .id(10L).userId(1L).status(OrderStatus.CONFIRMED)
                .totalAmount(BigDecimal.valueOf(5000))
                .shippingAddress("addr").build();

        when(orderRepository.findById(10L)).thenReturn(Optional.of(confirmedOrder));

        assertThrows(ValidationException.class,
            () -> paymentService.processPayment(10L, PaymentMethod.CREDIT_CARD),
            "Cannot pay for a non-PENDING order"
        );
    }

    @Test
    @DisplayName("getMyPayments() — returns payments for current user")
    void testGetMyPayments() {
        when(paymentRepository.findByUserId(1L)).thenReturn(java.util.List.of());
        assertDoesNotThrow(() -> paymentService.getMyPayments());
        verify(paymentRepository).findByUserId(1L);
    }
}
