package com.cognizant.order;

import java.util.List;
import java.util.Optional;

/**
 * OrderRepository — Interface (never changes across V1, V2, V3)
 *
 * V1: OrderRepositoryImpl  — raw JDBC
 * V2: OrderRepositoryJpaImpl — Spring Data JPA
 * OrderServiceImpl always calls this interface only.
 */
public interface OrderRepository {

    Order            save(Order order);
    Optional<Order>  findById(Long id);
    List<Order>      findByUserId(Long userId);
    List<Order>      findAll();
    void             updateStatus(Long orderId, OrderStatus newStatus);
    List<OrderItem>  findItemsByOrderId(Long orderId);
    void             saveOrderItems(Long orderId, List<OrderItem> items);
}
