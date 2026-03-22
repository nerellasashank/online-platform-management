package com.cognizant.payment;

import java.util.List;
import java.util.Optional;

/**
 * PaymentRepository — Interface (never changes across versions)
 */
public interface PaymentRepository {
    Payment          save(Payment payment);
    Optional<Payment> findById(Long id);
    Optional<Payment> findByOrderId(Long orderId);
    List<Payment>    findByUserId(Long userId);
    void             updateStatus(Long paymentId, PaymentStatus status);
}
