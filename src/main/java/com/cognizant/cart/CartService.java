package com.cognizant.cart;

/**
 * CartService — Interface for cart operations
 */
public interface CartService {
    Cart    getMyCart();
    void    addToCart(Long productId, int quantity);
    void    updateQuantity(Long productId, int newQuantity);
    void    removeFromCart(Long productId);
    void    clearCart();
}
