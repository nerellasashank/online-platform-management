package com.cognizant.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment — Model class with Builder pattern
 *
 * V2 NOTE: Add @Entity, @Table(name="payments") here.
 */
public class Payment {

    private final Long          id;
    private final Long          orderId;
    private final Long          userId;
    private final BigDecimal    amount;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus status;
    private final String        transactionRef;
    private final LocalDateTime paidAt;
    private final LocalDateTime createdAt;

    private Payment(Builder b) {
        this.id             = b.id;
        this.orderId        = b.orderId;
        this.userId         = b.userId;
        this.amount         = b.amount;
        this.paymentMethod  = b.paymentMethod;
        this.status         = b.status;
        this.transactionRef = b.transactionRef;
        this.paidAt         = b.paidAt;
        this.createdAt      = b.createdAt;
    }

    public Long          getId()             { return id; }
    public Long          getOrderId()        { return orderId; }
    public Long          getUserId()         { return userId; }
    public BigDecimal    getAmount()         { return amount; }
    public PaymentMethod getPaymentMethod()  { return paymentMethod; }
    public PaymentStatus getStatus()         { return status; }
    public String        getTransactionRef() { return transactionRef; }
    public LocalDateTime getPaidAt()         { return paidAt; }
    public LocalDateTime getCreatedAt()      { return createdAt; }

    @Override
    public String toString() {
        return String.format("Payment #%-4d | Order #%-4d | %-15s | %-10s | ₹%.2f",
                id, orderId, paymentMethod, status, amount);
    }

    public static class Builder {
        private Long          id;
        private Long          orderId;
        private Long          userId;
        private BigDecimal    amount;
        private PaymentMethod paymentMethod;
        private PaymentStatus status         = PaymentStatus.PENDING;
        private String        transactionRef;
        private LocalDateTime paidAt;
        private LocalDateTime createdAt      = LocalDateTime.now();

        public Builder id(Long id)                      { this.id = id; return this; }
        public Builder orderId(Long oid)                { this.orderId = oid; return this; }
        public Builder userId(Long uid)                 { this.userId = uid; return this; }
        public Builder amount(BigDecimal amt)           { this.amount = amt; return this; }
        public Builder paymentMethod(PaymentMethod pm)  { this.paymentMethod = pm; return this; }
        public Builder status(PaymentStatus status)     { this.status = status; return this; }
        public Builder transactionRef(String ref)       { this.transactionRef = ref; return this; }
        public Builder paidAt(LocalDateTime dt)         { this.paidAt = dt; return this; }
        public Builder createdAt(LocalDateTime dt)      { this.createdAt = dt; return this; }

        public Payment build() {
            if (orderId == null)  throw new IllegalStateException("orderId is required");
            if (userId == null)   throw new IllegalStateException("userId is required");
            if (amount == null)   throw new IllegalStateException("amount is required");
            if (paymentMethod == null) throw new IllegalStateException("paymentMethod is required");
            return new Payment(this);
        }
    }
}
