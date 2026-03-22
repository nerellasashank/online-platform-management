package com.cognizant.payment;

import java.math.BigDecimal;

/**
 * CashOnDelivery — Strategy Pattern Implementation
 *
 * No real payment processing — order is confirmed immediately,
 * payment collected at delivery.
 */
public class CashOnDelivery implements PaymentStrategy {

    @Override
    public String pay(BigDecimal amount) {
        System.out.println("\n  [COD] Cash on Delivery selected.");
        System.out.println("  [COD] Amount of ₹" + amount + " will be collected at delivery.");
        return "COD-" + System.currentTimeMillis();
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CASH_ON_DELIVERY;
    }
}
