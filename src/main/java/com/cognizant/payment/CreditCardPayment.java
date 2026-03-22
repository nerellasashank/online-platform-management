package com.cognizant.payment;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * CreditCardPayment — Strategy Pattern Implementation
 *
 * Simulates a credit card payment in CLI (V1).
 * In V2/V3, this would call an actual payment gateway API
 * (Razorpay, Stripe, etc.) — the interface stays identical.
 */
public class CreditCardPayment implements PaymentStrategy {

    @Override
    public String pay(BigDecimal amount) {
        // In V1 (CLI), we simulate the payment
        System.out.println("\n  [Credit Card] Processing payment of ₹" + amount + "...");
        System.out.println("  [Credit Card] Contacting payment gateway...");
        simulateProcessingDelay();
        String txnRef = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("  [Credit Card] Payment APPROVED. Ref: " + txnRef);
        return txnRef;
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    private void simulateProcessingDelay() {
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
    }
}
