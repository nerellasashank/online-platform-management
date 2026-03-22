package com.cognizant.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PaymentStrategyTest — Unit tests for all 3 PaymentStrategy implementations
 *
 * Tests: each strategy returns a non-null transaction ref,
 *        correct PaymentMethod enum returned, positive amounts handled
 * Type : Pure unit test — no mocks, no DB
 */
@DisplayName("PaymentStrategy Tests")
class PaymentStrategyTest {

    // ── CreditCardPayment ─────────────────────────────────────────────

    @Test
    @DisplayName("CreditCardPayment — pay() returns non-null transaction reference")
    void testCreditCardPayReturnsRef() {
        PaymentStrategy strategy = new CreditCardPayment();
        String ref = strategy.pay(BigDecimal.valueOf(1000));
        assertNotNull(ref, "Transaction reference must not be null");
        assertFalse(ref.isBlank(), "Transaction reference must not be blank");
    }

    @Test
    @DisplayName("CreditCardPayment — getMethod() returns CREDIT_CARD")
    void testCreditCardGetMethod() {
        PaymentStrategy strategy = new CreditCardPayment();
        assertEquals(PaymentMethod.CREDIT_CARD, strategy.getMethod());
    }

    @Test
    @DisplayName("CreditCardPayment — ref starts with CC-")
    void testCreditCardRefPrefix() {
        PaymentStrategy strategy = new CreditCardPayment();
        String ref = strategy.pay(BigDecimal.valueOf(5000));
        assertTrue(ref.startsWith("CC-"),
            "Credit card transaction ref should start with CC-");
    }

    // ── UPIPayment ────────────────────────────────────────────────────

    @Test
    @DisplayName("UPIPayment — pay() returns non-null UTR reference")
    void testUPIPayReturnsRef() {
        PaymentStrategy strategy = new UPIPayment();
        String ref = strategy.pay(BigDecimal.valueOf(2000));
        assertNotNull(ref, "UTR reference must not be null");
        assertFalse(ref.isBlank(), "UTR reference must not be blank");
    }

    @Test
    @DisplayName("UPIPayment — getMethod() returns UPI")
    void testUPIGetMethod() {
        PaymentStrategy strategy = new UPIPayment();
        assertEquals(PaymentMethod.UPI, strategy.getMethod());
    }

    @Test
    @DisplayName("UPIPayment — ref starts with UTR")
    void testUPIRefPrefix() {
        PaymentStrategy strategy = new UPIPayment();
        String ref = strategy.pay(BigDecimal.valueOf(3000));
        assertTrue(ref.startsWith("UTR"),
            "UPI transaction ref should start with UTR");
    }

    // ── CashOnDelivery ────────────────────────────────────────────────

    @Test
    @DisplayName("CashOnDelivery — pay() returns non-null reference")
    void testCODPayReturnsRef() {
        PaymentStrategy strategy = new CashOnDelivery();
        String ref = strategy.pay(BigDecimal.valueOf(500));
        assertNotNull(ref, "COD reference must not be null");
        assertFalse(ref.isBlank(), "COD reference must not be blank");
    }

    @Test
    @DisplayName("CashOnDelivery — getMethod() returns CASH_ON_DELIVERY")
    void testCODGetMethod() {
        PaymentStrategy strategy = new CashOnDelivery();
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, strategy.getMethod());
    }

    @Test
    @DisplayName("CashOnDelivery — ref starts with COD-")
    void testCODRefPrefix() {
        PaymentStrategy strategy = new CashOnDelivery();
        String ref = strategy.pay(BigDecimal.valueOf(1500));
        assertTrue(ref.startsWith("COD-"),
            "COD reference should start with COD-");
    }

    // ── Strategy interface contract ───────────────────────────────────

    @Test
    @DisplayName("Each strategy returns unique method — no overlap")
    void testEachStrategyHasUniqueMethod() {
        assertNotEquals(
            new CreditCardPayment().getMethod(),
            new UPIPayment().getMethod()
        );
        assertNotEquals(
            new UPIPayment().getMethod(),
            new CashOnDelivery().getMethod()
        );
        assertNotEquals(
            new CreditCardPayment().getMethod(),
            new CashOnDelivery().getMethod()
        );
    }
}
