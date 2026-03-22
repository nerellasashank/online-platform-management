package com.cognizant.shipping;

import java.time.LocalDateTime;

/**
 * Shipment — Model class with Builder pattern
 */
public class Shipment {

    private final Long           id;
    private final Long           orderId;
    private final Long           userId;
    private final ShipmentStatus status;
    private final String         trackingNumber;
    private final String         carrier;
    private final String         shippingAddress;
    private final LocalDateTime  dispatchedAt;
    private final LocalDateTime  deliveredAt;
    private final LocalDateTime  createdAt;

    private Shipment(Builder b) {
        this.id              = b.id;
        this.orderId         = b.orderId;
        this.userId          = b.userId;
        this.status          = b.status;
        this.trackingNumber  = b.trackingNumber;
        this.carrier         = b.carrier;
        this.shippingAddress = b.shippingAddress;
        this.dispatchedAt    = b.dispatchedAt;
        this.deliveredAt     = b.deliveredAt;
        this.createdAt       = b.createdAt;
    }

    public Long           getId()              { return id; }
    public Long           getOrderId()         { return orderId; }
    public Long           getUserId()          { return userId; }
    public ShipmentStatus getStatus()          { return status; }
    public String         getTrackingNumber()  { return trackingNumber; }
    public String         getCarrier()         { return carrier; }
    public String         getShippingAddress() { return shippingAddress; }
    public LocalDateTime  getDispatchedAt()    { return dispatchedAt; }
    public LocalDateTime  getDeliveredAt()     { return deliveredAt; }
    public LocalDateTime  getCreatedAt()       { return createdAt; }

    @Override
    public String toString() {
        return String.format(
            "Shipment #%-4d | Order #%-4d | Status: %-20s | Tracking: %s",
            id, orderId, status, trackingNumber != null ? trackingNumber : "Not assigned");
    }

    public static class Builder {
        private Long           id;
        private Long           orderId;
        private Long           userId;
        private ShipmentStatus status          = ShipmentStatus.PROCESSING;
        private String         trackingNumber;
        private String         carrier;
        private String         shippingAddress;
        private LocalDateTime  dispatchedAt;
        private LocalDateTime  deliveredAt;
        private LocalDateTime  createdAt       = LocalDateTime.now();

        public Builder id(Long id)                     { this.id = id; return this; }
        public Builder orderId(Long oid)               { this.orderId = oid; return this; }
        public Builder userId(Long uid)                { this.userId = uid; return this; }
        public Builder status(ShipmentStatus s)        { this.status = s; return this; }
        public Builder trackingNumber(String tn)       { this.trackingNumber = tn; return this; }
        public Builder carrier(String carrier)         { this.carrier = carrier; return this; }
        public Builder shippingAddress(String addr)    { this.shippingAddress = addr; return this; }
        public Builder dispatchedAt(LocalDateTime dt)  { this.dispatchedAt = dt; return this; }
        public Builder deliveredAt(LocalDateTime dt)   { this.deliveredAt = dt; return this; }
        public Builder createdAt(LocalDateTime dt)     { this.createdAt = dt; return this; }

        public Shipment build() {
            if (orderId == null) throw new IllegalStateException("orderId is required");
            if (userId == null)  throw new IllegalStateException("userId is required");
            return new Shipment(this);
        }
    }
}
