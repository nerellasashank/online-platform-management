package com.cognizant.cart;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private final Long id;
    private final Long userId;
    private final List<CartItem> items;
    private final LocalDateTime updatedAt;

    private Cart(Builder b) {
        this.id = b.id; this.userId = b.userId;
        this.items = b.items; this.updatedAt = b.updatedAt;
    }

    public Long getId()            { return id; }
    public Long getUserId()        { return userId; }
    public List<CartItem> getItems() { return items; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public BigDecimal getTotal() {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() { return items == null || items.isEmpty(); }

    public static class Builder {
        private Long id; private Long userId;
        private List<CartItem> items = new ArrayList<>();
        private LocalDateTime updatedAt = LocalDateTime.now();

        public Builder id(Long id)                 { this.id = id; return this; }
        public Builder userId(Long uid)            { this.userId = uid; return this; }
        public Builder items(List<CartItem> items) { this.items = items; return this; }
        public Builder updatedAt(LocalDateTime dt) { this.updatedAt = dt; return this; }

        public Cart build() {
            if (userId == null) throw new IllegalStateException("userId required");
            return new Cart(this);
        }
    }
}
