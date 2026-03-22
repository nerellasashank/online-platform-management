package com.cognizant.cart;

import java.util.Optional;

/**
 * CartRepository — Interface (never changes across versions)
 */
public interface CartRepository {
    Cart   getOrCreateCart(Long userId);
    Cart   findByUserId(Long userId);
    void   addItem(Long cartId, CartItem item);
    void   updateItemQuantity(Long cartId, Long productId, int newQty);
    void   removeItem(Long cartId, Long productId);
    void   clearCart(Long cartId);
    boolean itemExists(Long cartId, Long productId);
}
