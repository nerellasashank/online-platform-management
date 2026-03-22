package com.cognizant.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order — Model class with Builder pattern
 *
 * WHY BUILDER:
 *   Order is built in two stages:
 *   1. At checkout: userId, items, total, address are known
 *   2. After fetch from DB: id, status, createdAt are added
 *   Builder handles both cleanly without telescoping constructors.
 *
 * V2 NOTE: Add @Entity, @Table(name="orders") here.
 */
public class Order {

    private final Long          id;
    private final Long          userId;
    private final OrderStatus   status;
    private final BigDecimal    totalAmount;
    private final String        shippingAddress;
    private final List<OrderItem> items;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Order(Builder b) {
        this.id              = b.id;
        this.userId          = b.userId;
        this.status          = b.status;
        this.totalAmount     = b.totalAmount;
        this.shippingAddress = b.shippingAddress;
        this.items           = b.items;
        this.createdAt       = b.createdAt;
        this.updatedAt       = b.updatedAt;
    }

    public Long          getId()              { return id; }
    public Long          getUserId()          { return userId; }
    public OrderStatus   getStatus()          { return status; }
    public BigDecimal    getTotalAmount()     { return totalAmount; }
    public String        getShippingAddress() { return shippingAddress; }
    public List<OrderItem> getItems()         { return items; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public LocalDateTime getUpdatedAt()       { return updatedAt; }

    @Override
    public String toString() {
        return String.format("Order #%-5d | Status: %-12s | Total: ₹%-10.2f | Date: %s",
                id, status, totalAmount, createdAt != null
                        ? createdAt.toLocalDate().toString() : "");
    }

    // ── Builder ───────────────────────────────────────────────────────
    public static class Builder {
        private Long          id;
        private Long          userId;
        private OrderStatus   status          = OrderStatus.PENDING;
        private BigDecimal    totalAmount     = BigDecimal.ZERO;
        private String        shippingAddress;
        private List<OrderItem> items         = new ArrayList<>();
        private LocalDateTime createdAt       = LocalDateTime.now();
        private LocalDateTime updatedAt       = LocalDateTime.now();

        public Builder id(Long id)                        { this.id = id; return this; }
        public Builder userId(Long uid)                   { this.userId = uid; return this; }
        public Builder status(OrderStatus status)         { this.status = status; return this; }
        public Builder totalAmount(BigDecimal amt)        { this.totalAmount = amt; return this; }
        public Builder shippingAddress(String addr)       { this.shippingAddress = addr; return this; }
        public Builder items(List<OrderItem> items)       { this.items = items; return this; }
        public Builder createdAt(LocalDateTime dt)        { this.createdAt = dt; return this; }
        public Builder updatedAt(LocalDateTime dt)        { this.updatedAt = dt; return this; }

        public Order build() {
            if (userId == null)
                throw new IllegalStateException("Order userId is required");
            if (shippingAddress == null || shippingAddress.isBlank())
                throw new IllegalStateException("Order shippingAddress is required");
            return new Order(this);
        }
    }
}
