package com.cognizant.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderItem — snapshot of product at time of order
 */
public class OrderItem {
    private final Long id;
    private final Long orderId;
    private final Long productId;
    private final String productName;   // snapshot — never changes even if product is edited
    private final int quantity;
    private final BigDecimal unitPrice;  // snapshot price
    private final BigDecimal totalPrice;

    private OrderItem(Builder b) {
        this.id = b.id; this.orderId = b.orderId; this.productId = b.productId;
        this.productName = b.productName; this.quantity = b.quantity;
        this.unitPrice = b.unitPrice;
        this.totalPrice = b.unitPrice.multiply(BigDecimal.valueOf(b.quantity));
    }

    public Long getId()             { return id; }
    public Long getOrderId()        { return orderId; }
    public Long getProductId()      { return productId; }
    public String getProductName()  { return productName; }
    public int getQuantity()        { return quantity; }
    public BigDecimal getUnitPrice(){ return unitPrice; }
    public BigDecimal getTotalPrice(){ return totalPrice; }

    @Override
    public String toString() {
        return String.format("  %-30s x%-3d @ ₹%-10.2f = ₹%.2f",
                productName, quantity, unitPrice, totalPrice);
    }

    public static class Builder {
        private Long id; private Long orderId; private Long productId;
        private String productName; private int quantity; private BigDecimal unitPrice;

        public Builder id(Long id)               { this.id = id; return this; }
        public Builder orderId(Long oid)         { this.orderId = oid; return this; }
        public Builder productId(Long pid)       { this.productId = pid; return this; }
        public Builder productName(String name)  { this.productName = name; return this; }
        public Builder quantity(int qty)         { this.quantity = qty; return this; }
        public Builder unitPrice(BigDecimal p)   { this.unitPrice = p; return this; }

        public OrderItem build() {
            if (productId == null) throw new IllegalStateException("productId required");
            if (unitPrice == null) throw new IllegalStateException("unitPrice required");
            return new OrderItem(this);
        }
    }
}
