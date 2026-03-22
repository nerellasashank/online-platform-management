package com.cognizant.cart;

import java.math.BigDecimal;

public class CartItem {
    private final Long id;
    private final Long cartId;
    private final Long productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;

    private CartItem(Builder b) {
        this.id = b.id; this.cartId = b.cartId; this.productId = b.productId;
        this.productName = b.productName; this.quantity = b.quantity; this.unitPrice = b.unitPrice;
    }

    public Long getId() { return id; }
    public Long getCartId() { return cartId; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getSubtotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    @Override
    public String toString() {
        return String.format("  %-30s x%-3d @ ₹%-10.2f = ₹%.2f",
            productName, quantity, unitPrice, getSubtotal());
    }

    public static class Builder {
        private Long id; private Long cartId; private Long productId;
        private String productName; private int quantity = 1; private BigDecimal unitPrice;

        public Builder id(Long id)               { this.id = id; return this; }
        public Builder cartId(Long cid)          { this.cartId = cid; return this; }
        public Builder productId(Long pid)       { this.productId = pid; return this; }
        public Builder productName(String name)  { this.productName = name; return this; }
        public Builder quantity(int qty)         { this.quantity = qty; return this; }
        public Builder unitPrice(BigDecimal p)   { this.unitPrice = p; return this; }

        public CartItem build() {
            if (productId == null) throw new IllegalStateException("productId required");
            if (unitPrice == null) throw new IllegalStateException("unitPrice required");
            return new CartItem(this);
        }
    }
}
