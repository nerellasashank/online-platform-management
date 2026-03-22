package com.cognizant.payment;

import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.AppEvent;
import com.cognizant.common.event.EventBus;
import com.cognizant.common.event.EventType;
import com.cognizant.common.exception.NotFoundException;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PaymentServiceImpl — Facade + Strategy Pattern + Observer Publisher
 *
 * THREE responsibilities:
 *   1. FACADE    : coordinates validation, strategy execution, persistence
 *   2. STRATEGY  : selects correct PaymentStrategy based on user's choice
 *   3. PUBLISHER : fires PAYMENT_DONE event after successful payment
 *
 * EVENT:
 *   Publishes PAYMENT_DONE → OrderServiceImpl listens and confirms order
 */
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository   orderRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository   = orderRepository;
    }

    @Override
    public Payment processPayment(Long orderId, PaymentMethod method) {
        User user = Session.getInstance().requireLogin();

        // 1. Validate the order exists and belongs to this user
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        if (!order.getUserId().equals(user.getId()))
            throw new ValidationException("This order does not belong to you.");

        if (order.getStatus() != OrderStatus.PENDING)
            throw new ValidationException(
                "Order is already " + order.getStatus() + ". Cannot process payment.");

        // Check not already paid
        if (paymentRepository.findByOrderId(orderId).isPresent())
            throw new ValidationException("Payment already exists for order #" + orderId);

        // 2. Select the correct Strategy based on payment method
        PaymentStrategy strategy = selectStrategy(method);

        // 3. Execute the strategy — returns transaction reference
        String txnRef = strategy.pay(order.getTotalAmount());

        // 4. Save the payment record
        Payment payment = new Payment.Builder()
                .orderId(orderId)
                .userId(user.getId())
                .amount(order.getTotalAmount())
                .paymentMethod(method)
                .status(PaymentStatus.SUCCESS)
                .transactionRef(txnRef)
                .paidAt(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // 5. Fire PAYMENT_DONE event → OrderServiceImpl will update status to CONFIRMED
        EventBus.getInstance().publish(
            new AppEvent(EventType.PAYMENT_DONE, orderId));

        System.out.println("[PaymentService] Payment recorded. ID: " + savedPayment.getId());
        return savedPayment;
    }

    @Override
    public Optional<Payment> getPaymentByOrder(Long orderId) {
        Session.getInstance().requireLogin();
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    public List<Payment> getMyPayments() {
        User user = Session.getInstance().requireLogin();
        return paymentRepository.findByUserId(user.getId());
    }

    // ── Strategy Selector ─────────────────────────────────────────────
    /**
     * Factory-like selector: returns the correct PaymentStrategy
     * for the given PaymentMethod.
     *
     * Adding a new method = add one case here + one new Strategy class.
     * PaymentServiceImpl logic above is untouched.
     */
    private PaymentStrategy selectStrategy(PaymentMethod method) {
        return switch (method) {
            case CREDIT_CARD      -> new CreditCardPayment();
            case UPI              -> new UPIPayment();
            case CASH_ON_DELIVERY -> new CashOnDelivery();
        };
    }
}
