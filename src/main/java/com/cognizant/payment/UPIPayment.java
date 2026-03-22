package com.cognizant.payment;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * UPIPayment — Strategy Pattern Implementation
 *
 * Simulates a UPI payment in CLI (V1).
 */
public class UPIPayment implements PaymentStrategy {

    @Override
    public String pay(BigDecimal amount) {
        System.out.println("\n  [UPI] Initiating UPI payment of ₹" + amount + "...");
        System.out.println("  [UPI] Sending payment request to UPI handle...");
        simulateProcessingDelay();
        String utrRef = "UTR" + System.currentTimeMillis() % 1000000;
        System.out.println("  [UPI] Payment SUCCESSFUL. UTR: " + utrRef);
        return utrRef;
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.UPI;
    }

    private void simulateProcessingDelay() {
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}
    }
}
