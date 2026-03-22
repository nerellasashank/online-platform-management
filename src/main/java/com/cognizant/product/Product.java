package com.cognizant.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product — Model class with Builder pattern
 *
 * WHY BUILDER:
 *   Product has many fields. When fetching from DB all fields are set.
 *   When creating a new product, imageUrl is optional.
 *   Builder handles both cases cleanly.
 *
 * V2 NOTE: Add @Entity, @Table(name="products") here.
 */
public class Product {

    private final Long       id;
    private final Long       categoryId;
    private final String     categoryName; // joined from categories table
    private final String     name;
    private final String     description;
    private final BigDecimal price;
    private final int        stockQty;
    private final String     imageUrl;
    private final boolean    isActive;
    private final LocalDateTime createdAt;

    private Product(Builder b) {
        this.id           = b.id;
        this.categoryId   = b.categoryId;
        this.categoryName = b.categoryName;
        this.name         = b.name;
        this.description  = b.description;
        this.price        = b.price;
        this.stockQty     = b.stockQty;
        this.imageUrl     = b.imageUrl;
        this.isActive     = b.isActive;
        this.createdAt    = b.createdAt;
    }

    public Long       getId()           { return id; }
    public Long       getCategoryId()   { return categoryId; }
    public String     getCategoryName() { return categoryName; }
    public String     getName()         { return name; }
    public String     getDescription()  { return description; }
    public BigDecimal getPrice()        { return price; }
    public int        getStockQty()     { return stockQty; }
    public String     getImageUrl()     { return imageUrl; }
    public boolean    isActive()        { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public boolean isInStock()          { return stockQty > 0; }

    @Override
    public String toString() {
        return String.format("%-5d %-30s %-15s ₹%-10.2f Stock: %d",
            id, name, categoryName != null ? categoryName : "", price, stockQty);
    }

    public static class Builder {
        private Long        id;
        private Long        categoryId;
        private String      categoryName;
        private String      name;
        private String      description;
        private BigDecimal  price;
        private int         stockQty   = 0;
        private String      imageUrl;
        private boolean     isActive   = true;
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder id(Long id)                    { this.id = id; return this; }
        public Builder categoryId(Long cid)           { this.categoryId = cid; return this; }
        public Builder categoryName(String cn)        { this.categoryName = cn; return this; }
        public Builder name(String name)              { this.name = name; return this; }
        public Builder description(String desc)       { this.description = desc; return this; }
        public Builder price(BigDecimal price)        { this.price = price; return this; }
        public Builder stockQty(int qty)              { this.stockQty = qty; return this; }
        public Builder imageUrl(String url)           { this.imageUrl = url; return this; }
        public Builder isActive(boolean active)       { this.isActive = active; return this; }
        public Builder createdAt(LocalDateTime dt)    { this.createdAt = dt; return this; }

        public Product build() {
            if (name == null || name.isBlank())
                throw new IllegalStateException("Product name is required");
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalStateException("Product price must be greater than 0");
            if (categoryId == null)
                throw new IllegalStateException("Product categoryId is required");
            return new Product(this);
        }
    }
}
