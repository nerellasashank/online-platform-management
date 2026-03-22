package com.cognizant.review;

import java.time.LocalDateTime;

/**
 * Review — Model class with Builder pattern
 *
 * Business rule enforced by ReviewServiceImpl:
 *   A review can only be submitted for an order that is DELIVERED.
 *   One review per user per product per order.
 *
 * V2 NOTE: Add @Entity, @Table(name="reviews") here.
 */
public class Review {

    private final Long          id;
    private final Long          productId;
    private final Long          userId;
    private final Long          orderId;
    private final int           rating;       // 1 to 5
    private final String        comment;
    private final LocalDateTime createdAt;

    // Optional display fields — populated by join query
    private final String        productName;
    private final String        userName;

    private Review(Builder b) {
        this.id          = b.id;
        this.productId   = b.productId;
        this.userId      = b.userId;
        this.orderId     = b.orderId;
        this.rating      = b.rating;
        this.comment     = b.comment;
        this.createdAt   = b.createdAt;
        this.productName = b.productName;
        this.userName    = b.userName;
    }

    public Long          getId()          { return id; }
    public Long          getProductId()   { return productId; }
    public Long          getUserId()      { return userId; }
    public Long          getOrderId()     { return orderId; }
    public int           getRating()      { return rating; }
    public String        getComment()     { return comment; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public String        getProductName() { return productName; }
    public String        getUserName()    { return userName; }

    /** Returns star string e.g. ★★★★☆ for rating 4 */
    public String getStars() {
        return "★".repeat(rating) + "☆".repeat(5 - rating);
    }

    @Override
    public String toString() {
        return String.format("  %s  %-30s \"%s\"  — %s",
            getStars(),
            productName != null ? productName : "Product #" + productId,
            comment != null ? comment : "",
            userName != null ? userName : "User #" + userId);
    }

    public static class Builder {
        private Long          id;
        private Long          productId;
        private Long          userId;
        private Long          orderId;
        private int           rating;
        private String        comment;
        private LocalDateTime createdAt   = LocalDateTime.now();
        private String        productName;
        private String        userName;

        public Builder id(Long id)                  { this.id = id; return this; }
        public Builder productId(Long pid)          { this.productId = pid; return this; }
        public Builder userId(Long uid)             { this.userId = uid; return this; }
        public Builder orderId(Long oid)            { this.orderId = oid; return this; }
        public Builder rating(int rating)           { this.rating = rating; return this; }
        public Builder comment(String comment)      { this.comment = comment; return this; }
        public Builder createdAt(LocalDateTime dt)  { this.createdAt = dt; return this; }
        public Builder productName(String name)     { this.productName = name; return this; }
        public Builder userName(String name)        { this.userName = name; return this; }

        public Review build() {
            if (productId == null) throw new IllegalStateException("productId required");
            if (userId == null)    throw new IllegalStateException("userId required");
            if (orderId == null)   throw new IllegalStateException("orderId required");
            if (rating < 1 || rating > 5)
                throw new IllegalStateException("Rating must be between 1 and 5");
            return new Review(this);
        }
    }
}
