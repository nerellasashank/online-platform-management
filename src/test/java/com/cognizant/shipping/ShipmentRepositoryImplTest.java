package com.cognizant.shipping;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ShipmentRepositoryImplTest — Integration tests for ShipmentRepositoryImpl
 *
 * REQUIREMENT: MySQL running. An order must exist in DB.
 */
@DisplayName("ShipmentRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ShipmentRepositoryImplTest {

    private static ShipmentRepository shipmentRepository;
    private static Connection         connection;
    private static Long               testShipmentId;

    private static final Long TEST_ORDER_ID = 1L;
    private static final Long TEST_USER_ID  = 3L;

    @BeforeAll
    static void setUpAll() {
        connection          = DBConnection.getInstance().getConnection();
        shipmentRepository  = new ShipmentRepositoryImpl(connection);
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("save() — creates shipment and returns with ID")
    void testSaveShipment() {
        Shipment shipment = new Shipment.Builder()
                .orderId(TEST_ORDER_ID)
                .userId(TEST_USER_ID)
                .status(ShipmentStatus.PROCESSING)
                .shippingAddress("123 Test Street, Hyderabad")
                .build();

        Shipment saved = shipmentRepository.save(shipment);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals(ShipmentStatus.PROCESSING, saved.getStatus());
        assertEquals(TEST_ORDER_ID, saved.getOrderId());

        testShipmentId = saved.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("findById() — returns shipment by ID")
    void testFindById() {
        assertNotNull(testShipmentId);
        Optional<Shipment> result = shipmentRepository.findById(testShipmentId);
        assertTrue(result.isPresent());
        assertEquals(testShipmentId, result.get().getId());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("findByOrderId() — returns shipment for order")
    void testFindByOrderId() {
        Optional<Shipment> result = shipmentRepository.findByOrderId(TEST_ORDER_ID);
        assertTrue(result.isPresent());
        assertEquals(TEST_ORDER_ID, result.get().getOrderId());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("findByUserId() — returns shipments for user")
    void testFindByUserId() {
        List<Shipment> shipments = shipmentRepository.findByUserId(TEST_USER_ID);
        assertNotNull(shipments);
        assertFalse(shipments.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("updateStatus() — correctly updates shipment status")
    void testUpdateStatus() {
        assertNotNull(testShipmentId);
        shipmentRepository.updateStatus(testShipmentId, ShipmentStatus.DISPATCHED);

        Optional<Shipment> updated = shipmentRepository.findById(testShipmentId);
        assertTrue(updated.isPresent());
        assertEquals(ShipmentStatus.DISPATCHED, updated.get().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("updateTracking() — updates tracking number and carrier")
    void testUpdateTracking() {
        assertNotNull(testShipmentId);
        shipmentRepository.updateTracking(testShipmentId, "BD123456789", "BlueDart");

        Optional<Shipment> updated = shipmentRepository.findById(testShipmentId);
        assertTrue(updated.isPresent());
        assertEquals("BD123456789", updated.get().getTrackingNumber());
        assertEquals("BlueDart", updated.get().getCarrier());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("updateStatus() DELIVERED — sets delivered_at timestamp")
    void testUpdateStatusDelivered() {
        assertNotNull(testShipmentId);
        shipmentRepository.updateStatus(testShipmentId, ShipmentStatus.DELIVERED);

        Optional<Shipment> updated = shipmentRepository.findById(testShipmentId);
        assertTrue(updated.isPresent());
        assertEquals(ShipmentStatus.DELIVERED, updated.get().getStatus());
        assertNotNull(updated.get().getDeliveredAt(),
            "delivered_at must be set when status is DELIVERED");
    }
}
