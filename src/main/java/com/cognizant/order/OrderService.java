package com.cognizant.order;

import java.util.List;
import java.util.Optional;

/**
 * OrderService — Interface for order domain operations
 *
 * Called by OrderMenu (V1) and OrderController (V2).
 * This interface NEVER changes across versions.
 */
public interface OrderService {

    /**
     * Converts the current user's cart into a confirmed order.
     * Fires ORDER_PLACED event on EventBus after creation.
     *
     * @param shippingAddress the delivery address for this order
     * @return the newly created Order
     */
    Order           placeOrder(String shippingAddress);

    /**
     * Returns all orders placed by the currently logged-in user.
     */
    List<Order>     getMyOrders();

    /**
     * Returns a specific order by ID.
     * Admin can view any order. Customer can only view their own.
     */
    Optional<Order> getOrderById(Long orderId);

    /**
     * Returns all orders in the system. Admin only.
     */
    List<Order>     getAllOrders();

    /**
     * Cancels a pending order. Customer can cancel their own PENDING orders.
     */
    void            cancelOrder(Long orderId);

    /**
     * Updates order status. Used internally by event listeners.
     */
    void            updateStatus(Long orderId, OrderStatus status);
}
