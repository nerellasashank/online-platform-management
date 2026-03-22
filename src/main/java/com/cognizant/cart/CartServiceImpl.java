package com.cognizant.cart;

import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.product.Product;
import com.cognizant.product.ProductRepository;

/**
 * CartServiceImpl — Facade Pattern
 *
 * NOTE: CartService directly uses ProductRepository (not ProductService)
 * to check stock. This is the ONE allowed cross-domain direct dependency
 * in V1 since both live in the same monolith. In V3, this becomes
 * an HTTP call to Product microservice via Feign client.
 */
public class CartServiceImpl implements CartService {

    private final CartRepository    cartRepository;
    private final ProductRepository productRepository;

    public CartServiceImpl(CartRepository cartRepository,
                           ProductRepository productRepository) {
        this.cartRepository    = cartRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Cart getMyCart() {
        User user = Session.getInstance().requireLogin();
        return cartRepository.getOrCreateCart(user.getId());
    }

    @Override
    public void addToCart(Long productId, int quantity) {
        User user = Session.getInstance().requireLogin();

        if (quantity <= 0)
            throw new ValidationException("Quantity must be at least 1.");

        // Validate product exists and has enough stock
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ValidationException("Product not found: " + productId));

        if (!product.isInStock())
            throw new ValidationException("Sorry, '" + product.getName() + "' is out of stock.");

        if (quantity > product.getStockQty())
            throw new ValidationException("Only " + product.getStockQty()
                + " units available for '" + product.getName() + "'.");

        Cart cart = cartRepository.getOrCreateCart(user.getId());

        if (cartRepository.itemExists(cart.getId(), productId)) {
            // Update quantity if already in cart
            CartItem existing = cart.getItems().stream()
                    .filter(i -> i.getProductId().equals(productId))
                    .findFirst().orElseThrow();
            int newQty = existing.getQuantity() + quantity;
            if (newQty > product.getStockQty())
                throw new ValidationException("Cannot add more than available stock ("
                    + product.getStockQty() + " units).");
            cartRepository.updateItemQuantity(cart.getId(), productId, newQty);
        } else {
            CartItem newItem = new CartItem.Builder()
                    .cartId(cart.getId())
                    .productId(productId)
                    .productName(product.getName())
                    .quantity(quantity)
                    .unitPrice(product.getPrice())
                    .build();
            cartRepository.addItem(cart.getId(), newItem);
        }
    }

    @Override
    public void updateQuantity(Long productId, int newQuantity) {
        User user = Session.getInstance().requireLogin();
        if (newQuantity <= 0)
            throw new ValidationException("Quantity must be at least 1. Use remove to delete.");

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ValidationException("Product not found."));

        if (newQuantity > product.getStockQty())
            throw new ValidationException("Only " + product.getStockQty() + " units available.");

        Cart cart = cartRepository.getOrCreateCart(user.getId());
        cartRepository.updateItemQuantity(cart.getId(), productId, newQuantity);
    }

    @Override
    public void removeFromCart(Long productId) {
        User user = Session.getInstance().requireLogin();
        Cart cart = cartRepository.getOrCreateCart(user.getId());
        cartRepository.removeItem(cart.getId(), productId);
    }

    @Override
    public void clearCart() {
        User user = Session.getInstance().requireLogin();
        Cart cart = cartRepository.getOrCreateCart(user.getId());
        cartRepository.clearCart(cart.getId());
    }
}
