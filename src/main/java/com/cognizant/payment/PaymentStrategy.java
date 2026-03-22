package com.cognizant.payment;

import java.math.BigDecimal;

/**
 * PaymentStrategy — Strategy Pattern Interface
 *
 * WHY STRATEGY:
 *   Payment method is selected at runtime by the user.
 *   Without Strategy, PaymentServiceImpl would have:
 *     if (method == CREDIT_CARD) { ... }
 *     else if (method == UPI) { ... }
 *     else if (method == COD) { ... }
 *
 *   Every new payment method means editing PaymentServiceImpl.
 *   With Strategy: add a new class implementing this interface.
 *   PaymentServiceImpl never changes.
 *
 * V2 NOTE: Same interface. Spring @Component on each impl.
 */
public interface PaymentStrategy {

    /**
     * Executes the payment for the given amount.
     *
     * @param amount the amount to charge
     * @return a transaction reference string (UTR, auth code, etc.)
     * @throws com.cognizant.common.exception.AppException if payment fails
     */
    String pay(BigDecimal amount);

    /**
     * Returns the PaymentMethod enum value this strategy handles.
     * Used by PaymentServiceImpl to record which method was used.
     */
    PaymentMethod getMethod();
}
