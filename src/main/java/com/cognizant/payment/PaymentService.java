package com.cognizant.payment;

import java.util.List;
import java.util.Optional;

/**
 * PaymentService — Interface (never changes across versions)
 */
public interface PaymentService {
    Payment         processPayment(Long orderId, PaymentMethod method);
    Optional<Payment> getPaymentByOrder(Long orderId);
    List<Payment>   getMyPayments();
}
