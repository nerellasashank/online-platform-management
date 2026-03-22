package com.cognizant.shipping;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.AppEvent;
import com.cognizant.common.event.EventListener;
import com.cognizant.common.event.EventType;
import com.cognizant.common.exception.NotFoundException;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;

import java.util.List;
import java.util.Optional;

/**
 * ShippingServiceImpl — Facade Pattern + Observer (EventListener)
 *
 * TWO responsibilities:
 *   1. FACADE   : manages shipment tracking and status updates
 *   2. OBSERVER : subscribes to ORDER_PLACED event via EventBus
 *                 auto-creates a Shipment row when an order is placed
 *
 * EVENTS:
 *   Subscribes : ORDER_PLACED  → auto-creates Shipment record
 *   Publishes  : ORDER_DELIVERED (fires when status set to DELIVERED)
 *                → ReviewServiceImpl can listen in V2/V3
 *
 * V3 MIGRATION:
 *   onEvent() becomes @KafkaListener on topic "order-placed".
 *   Logic inside is IDENTICAL.
 */
public class ShippingServiceImpl implements ShippingService, EventListener {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository    orderRepository;

    public ShippingServiceImpl(ShipmentRepository shipmentRepository,
                               OrderRepository orderRepository) {
        this.shipmentRepository = shipmentRepository;
        this.orderRepository    = orderRepository;
    }

    // ── Observer: reacts to ORDER_PLACED ─────────────────────────────
    /**
     * Called automatically by EventBus when OrderServiceImpl
     * fires ORDER_PLACED after a successful checkout.
     *
     * Creates a Shipment record with status PROCESSING.
     * The payload is the orderId (Long).
     */
    @Override
    public void onEvent(AppEvent event) {
        if (event.getType() == EventType.ORDER_PLACED) {
            Long orderId = (Long) event.getPayload();

            // Load order to get userId and shippingAddress
            orderRepository.findById(orderId).ifPresent(order -> {
                Shipment shipment = new Shipment.Builder()
                        .orderId(orderId)
                        .userId(order.getUserId())
                        .status(ShipmentStatus.PROCESSING)
                        .shippingAddress(order.getShippingAddress())
                        .build();

                shipmentRepository.save(shipment);
                System.out.println("[ShippingService] Shipment created for Order #"
                        + orderId + " — Status: PROCESSING");
            });
        }
    }

    // ── Customer: track shipment ──────────────────────────────────────
    @Override
    public Optional<Shipment> trackMyShipment(Long orderId) {
        Session.getInstance().requireLogin();
        return shipmentRepository.findByOrderId(orderId);
    }

    @Override
    public List<Shipment> getMyShipments() {
        User user = Session.getInstance().requireLogin();
        return shipmentRepository.findByUserId(user.getId());
    }

    // ── Manager/Admin: update shipment status ─────────────────────────
    @Override
    public void updateShipmentStatus(Long shipmentId, ShipmentStatus status) {
        // Only MANAGER or ADMIN can update shipment status
        User user = Session.getInstance().requireLogin();
        if (user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN) {
            throw new ValidationException(
                "Access denied. Only MANAGER or ADMIN can update shipment status.");
        }

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new NotFoundException(
                    "Shipment not found: " + shipmentId));

        shipmentRepository.updateStatus(shipmentId, status);

        // When shipment is DELIVERED, update the order status too
        if (status == ShipmentStatus.DELIVERED) {
            orderRepository.updateStatus(shipment.getOrderId(), OrderStatus.DELIVERED);
            System.out.println("[ShippingService] Order #"
                    + shipment.getOrderId() + " marked as DELIVERED.");
        }

        System.out.println("[ShippingService] Shipment #" + shipmentId
                + " updated to: " + status);
    }

    @Override
    public void updateTracking(Long shipmentId, String trackingNumber, String carrier) {
        User user = Session.getInstance().requireLogin();
        if (user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN) {
            throw new ValidationException(
                "Access denied. Only MANAGER or ADMIN can update tracking details.");
        }
        if (trackingNumber == null || trackingNumber.isBlank())
            throw new ValidationException("Tracking number cannot be empty.");

        shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new NotFoundException(
                    "Shipment not found: " + shipmentId));

        shipmentRepository.updateTracking(shipmentId, trackingNumber, carrier);
        System.out.println("[ShippingService] Tracking updated for Shipment #" + shipmentId);
    }
}
