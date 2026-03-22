package com.cognizant.order;

import com.cognizant.cart.Cart;
import com.cognizant.cart.CartItem;
import com.cognizant.cart.CartRepository;
import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.AppEvent;
import com.cognizant.common.event.EventBus;
import com.cognizant.common.event.EventListener;
import com.cognizant.common.event.EventType;
import com.cognizant.common.exception.NotFoundException;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.product.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * OrderServiceImpl — Facade Pattern + Observer (EventListener)
 *
 * TWO responsibilities:
 *   1. FACADE: coordinates cart → order conversion, validation, persistence
 *   2. OBSERVER: subscribes to PAYMENT_DONE event to update order status to CONFIRMED
 *
 * EVENTS:
 *   Publishes : ORDER_PLACED  → ShippingServiceImpl listens
 *   Subscribes: PAYMENT_DONE → updates order status to CONFIRMED
 *
 * This class is IDENTICAL in V2.
 * In V3, EventBus becomes Kafka — only publish/subscribe calls change.
 */
public class OrderServiceImpl implements OrderService, EventListener {

    private final OrderRepository   orderRepository;
    private final CartRepository    cartRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartRepository cartRepository,
                            ProductRepository productRepository) {
        this.orderRepository   = orderRepository;
        this.cartRepository    = cartRepository;
        this.productRepository = productRepository;
    }

    // ── placeOrder ────────────────────────────────────────────────────
    @Override
    public Order placeOrder(String shippingAddress) {
        User user = Session.getInstance().requireLogin();

        if (shippingAddress == null || shippingAddress.isBlank())
            throw new ValidationException("Shipping address is required.");

        // 1. Load cart and validate it is not empty
        Cart cart = cartRepository.getOrCreateCart(user.getId());
        if (cart.isEmpty())
            throw new ValidationException(
                "Your cart is empty. Add products before placing an order.");

        // 2. Convert cart items → order items + compute total
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(ci -> new OrderItem.Builder()
                        .productId(ci.getProductId())
                        .productName(ci.getProductName())
                        .quantity(ci.getQuantity())
                        .unitPrice(ci.getUnitPrice())
                        .build())
                .collect(Collectors.toList());

        BigDecimal total = cart.getTotal();

        // 3. Decrement stock for each product
        for (CartItem item : cart.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(product -> {
                int newStock = product.getStockQty() - item.getQuantity();
                if (newStock < 0)
                    throw new ValidationException(
                        "Insufficient stock for: " + product.getName());
                productRepository.updateStock(product.getId(), newStock);
            });
        }

        // 4. Build and save order
        Order newOrder = new Order.Builder()
                .userId(user.getId())
                .status(OrderStatus.PENDING)
                .totalAmount(total)
                .shippingAddress(shippingAddress.trim())
                .items(orderItems)
                .build();

        Order savedOrder = orderRepository.save(newOrder);

        // 5. Clear the cart after successful order
        cartRepository.clearCart(cart.getId());

        // 6. Fire ORDER_PLACED event → ShippingServiceImpl will listen
        EventBus.getInstance().publish(
            new AppEvent(EventType.ORDER_PLACED, savedOrder.getId()));

        System.out.println("[OrderService] Order placed successfully. ID: "
            + savedOrder.getId());

        return savedOrder;
    }

    // ── Queries ───────────────────────────────────────────────────────
    @Override
    public List<Order> getMyOrders() {
        User user = Session.getInstance().requireLogin();
        return orderRepository.findByUserId(user.getId());
    }

    @Override
    public Optional<Order> getOrderById(Long orderId) {
        User user = Session.getInstance().requireLogin();
        Optional<Order> order = orderRepository.findById(orderId);

        // Customers can only view their own orders
        if (order.isPresent() && user.getRole() == Role.USER
                && !order.get().getUserId().equals(user.getId())) {
            throw new ValidationException("Access denied. This is not your order.");
        }
        return order;
    }

    @Override
    public List<Order> getAllOrders() {
        Session.getInstance().requireRole(Role.ADMIN);
        return orderRepository.findAll();
    }

    @Override
    public void cancelOrder(Long orderId) {
        User user = Session.getInstance().requireLogin();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        // Customer can only cancel their own order
        if (user.getRole() == Role.USER && !order.getUserId().equals(user.getId()))
            throw new ValidationException("Access denied. This is not your order.");

        if (order.getStatus() != OrderStatus.PENDING)
            throw new ValidationException(
                "Only PENDING orders can be cancelled. Current status: " + order.getStatus());

        orderRepository.updateStatus(orderId, OrderStatus.CANCELLED);
        System.out.println("[OrderService] Order #" + orderId + " cancelled.");
    }

    @Override
    public void updateStatus(Long orderId, OrderStatus status) {
        orderRepository.updateStatus(orderId, status);
    }

    // ── Observer: reacts to PAYMENT_DONE ─────────────────────────────
    /**
     * Called by EventBus when PaymentServiceImpl fires PAYMENT_DONE.
     * Updates order status from PENDING → CONFIRMED.
     *
     * V3 MIGRATION:
     *   This becomes a @KafkaListener on topic "payment-done".
     *   The logic inside is identical — only the annotation changes.
     */
    @Override
    public void onEvent(AppEvent event) {
        if (event.getType() == EventType.PAYMENT_DONE) {
            Long orderId = (Long) event.getPayload();
            orderRepository.updateStatus(orderId, OrderStatus.CONFIRMED);
            System.out.println("[OrderService] Order #" + orderId
                + " confirmed after payment.");
        }
    }
}
