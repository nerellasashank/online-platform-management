package com.cognizant.shipping;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository {
    Shipment          save(Shipment shipment);
    Optional<Shipment> findByOrderId(Long orderId);
    Optional<Shipment> findById(Long id);
    List<Shipment>    findByUserId(Long userId);
    void              updateStatus(Long shipmentId, ShipmentStatus status);
    void              updateTracking(Long shipmentId, String trackingNumber, String carrier);
}
