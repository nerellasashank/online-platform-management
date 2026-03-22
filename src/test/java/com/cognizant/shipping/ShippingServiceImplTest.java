package com.cognizant.shipping;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.AppEvent;
import com.cognizant.common.event.EventType;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.Order;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ShippingServiceImplTest — Unit tests for ShippingServiceImpl
 *
 * Tests: ORDER_PLACED event auto-creates shipment,
 *        status update by manager, access denial for customer
 */
@DisplayName("ShippingServiceImpl Tests")
class ShippingServiceImplTest {

    @Mock private ShipmentRepository shipmentRepository;
    @Mock private OrderRepository    orderRepository;

    private ShippingServiceImpl shippingService;
    private AutoCloseable       mocks;

    private static final User MANAGER = new User.Builder()
            .id(1L).name("Manager").email("mgr@test.com")
            .passwordHash("hash").role(Role.MANAGER).build();

    private static final User CUSTOMER = new User.Builder()
            .id(2L).name("Customer").email("cust@test.com")
            .passwordHash("hash").role(Role.USER).build();

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        shippingService = new ShippingServiceImpl(shipmentRepository, orderRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        mocks.close();
    }

    // ── Observer Tests ────────────────────────────────────────────────

    @Test
    @DisplayName("onEvent() ORDER_PLACED — auto-creates shipment record")
    void testOnEventOrderPlacedCreatesShipment() {
        Order order = new Order.Builder()
                .id(1L).userId(2L).status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(1000))
                .shippingAddress("123 Main Street").build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Shipment savedShipment = new Shipment.Builder()
                .id(1L).orderId(1L).userId(2L)
                .status(ShipmentStatus.PROCESSING)
                .shippingAddress("123 Main Street").build();

        when(shipmentRepository.save(any())).thenReturn(savedShipment);

        AppEvent event = new AppEvent(EventType.ORDER_PLACED, 1L);
        shippingService.onEvent(event);

        verify(shipmentRepository).save(any(Shipment.class));
    }

    @Test
    @DisplayName("onEvent() PAYMENT_DONE — ignored (not subscribed to this event)")
    void testOnEventPaymentDoneIgnored() {
        AppEvent event = new AppEvent(EventType.PAYMENT_DONE, 1L);
        shippingService.onEvent(event);
        verify(shipmentRepository, never()).save(any());
    }

    // ── Status Update Tests ───────────────────────────────────────────

    @Test
    @DisplayName("updateShipmentStatus() — Manager can update status")
    void testUpdateStatusByManager() {
        Session.getInstance().setCurrentUser(MANAGER);

        Shipment shipment = new Shipment.Builder()
                .id(1L).orderId(10L).userId(2L)
                .status(ShipmentStatus.PROCESSING)
                .shippingAddress("addr").build();

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

        assertDoesNotThrow(() ->
            shippingService.updateShipmentStatus(1L, ShipmentStatus.DISPATCHED));

        verify(shipmentRepository).updateStatus(1L, ShipmentStatus.DISPATCHED);
    }

    @Test
    @DisplayName("updateShipmentStatus() — Customer cannot update status")
    void testUpdateStatusByCustomerDenied() {
        Session.getInstance().setCurrentUser(CUSTOMER);

        assertThrows(ValidationException.class,
            () -> shippingService.updateShipmentStatus(1L, ShipmentStatus.DISPATCHED),
            "Customer should not be allowed to update shipment status"
        );
        verify(shipmentRepository, never()).updateStatus(any(), any());
    }

    @Test
    @DisplayName("updateShipmentStatus() DELIVERED — also updates order status")
    void testUpdateStatusDeliveredUpdatesOrder() {
        Session.getInstance().setCurrentUser(MANAGER);

        Shipment shipment = new Shipment.Builder()
                .id(1L).orderId(10L).userId(2L)
                .status(ShipmentStatus.IN_TRANSIT)
                .shippingAddress("addr").build();

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

        shippingService.updateShipmentStatus(1L, ShipmentStatus.DELIVERED);

        verify(shipmentRepository).updateStatus(1L, ShipmentStatus.DELIVERED);
        verify(orderRepository).updateStatus(10L, OrderStatus.DELIVERED);
    }

    // ── Track Tests ───────────────────────────────────────────────────

    @Test
    @DisplayName("getMyShipments() — returns shipments for logged-in user")
    void testGetMyShipments() {
        Session.getInstance().setCurrentUser(CUSTOMER);
        when(shipmentRepository.findByUserId(2L)).thenReturn(List.of());

        List<Shipment> result = shippingService.getMyShipments();

        assertNotNull(result);
        verify(shipmentRepository).findByUserId(2L);
    }
}
