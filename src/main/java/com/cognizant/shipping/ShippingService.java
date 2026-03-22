package com.cognizant.shipping;

import java.util.List;
import java.util.Optional;

public interface ShippingService {
    Optional<Shipment> trackMyShipment(Long orderId);
    List<Shipment>     getMyShipments();
    void               updateShipmentStatus(Long shipmentId, ShipmentStatus status);
    void               updateTracking(Long shipmentId, String trackingNumber, String carrier);
}
