package com.cognizant.cart;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CartRepositoryImplTest — Integration tests for CartRepositoryImpl
 *
 * REQUIREMENT: MySQL running with online_shopping_db schema loaded.
 *              A valid user must exist (run 03_users.sql first).
 */
@DisplayName("CartRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CartRepositoryImplTest {

    private static CartRepository cartRepository;
    private static Connection     connection;

    // Use the seeded test customer user ID from 03_users.sql
    private static final Long TEST_USER_ID = 3L;
    private static Long cartId;

    @BeforeAll
    static void setUpAll() {
        connection     = DBConnection.getInstance().getConnection();
        cartRepository = new CartRepositoryImpl(connection);
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("getOrCreateCart() — creates cart for user if not exists")
    void testGetOrCreateCart() {
        Cart cart = cartRepository.getOrCreateCart(TEST_USER_ID);
        assertNotNull(cart);
        assertNotNull(cart.getId());
        assertEquals(TEST_USER_ID, cart.getUserId());
        cartId = cart.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("getOrCreateCart() — returns same cart on second call")
    void testGetOrCreateCartIdempotent() {
        Cart cart1 = cartRepository.getOrCreateCart(TEST_USER_ID);
        Cart cart2 = cartRepository.getOrCreateCart(TEST_USER_ID);
        assertEquals(cart1.getId(), cart2.getId(),
            "Should return the same cart ID for the same user");
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("addItem() — adds a cart item successfully")
    void testAddItem() {
        assertNotNull(cartId);

        // Use a product ID from seed data (Samsung Galaxy S24 = id 1)
        CartItem item = new CartItem.Builder()
                .cartId(cartId)
                .productId(1L)
                .productName("Samsung Galaxy S24")
                .quantity(1)
                .unitPrice(BigDecimal.valueOf(79999))
                .build();

        assertDoesNotThrow(() -> cartRepository.addItem(cartId, item));
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("findByUserId() — returns cart with items")
    void testFindByUserIdWithItems() {
        Cart cart = cartRepository.findByUserId(TEST_USER_ID);
        assertNotNull(cart);
        assertFalse(cart.isEmpty(), "Cart should have at least one item");
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("updateItemQuantity() — updates quantity for product in cart")
    void testUpdateItemQuantity() {
        assertNotNull(cartId);
        assertDoesNotThrow(() ->
            cartRepository.updateItemQuantity(cartId, 1L, 3));

        Cart cart = cartRepository.findByUserId(TEST_USER_ID);
        cart.getItems().stream()
            .filter(i -> i.getProductId().equals(1L))
            .findFirst()
            .ifPresent(i -> assertEquals(3, i.getQuantity()));
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("itemExists() — returns true for existing item")
    void testItemExists() {
        assertNotNull(cartId);
        assertTrue(cartRepository.itemExists(cartId, 1L));
        assertFalse(cartRepository.itemExists(cartId, 9999L));
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("removeItem() — removes specific item from cart")
    void testRemoveItem() {
        assertNotNull(cartId);
        cartRepository.removeItem(cartId, 1L);
        assertFalse(cartRepository.itemExists(cartId, 1L));
    }

    @Test
    @org.junit.jupiter.api.Order(8)
    @DisplayName("clearCart() — removes all items from cart")
    void testClearCart() {
        assertNotNull(cartId);
        cartRepository.clearCart(cartId);
        Cart cart = cartRepository.findByUserId(TEST_USER_ID);
        assertTrue(cart.isEmpty(), "Cart should be empty after clear");
    }
}
