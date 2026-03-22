package com.cognizant.cart;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.product.Product;
import com.cognizant.product.ProductRepository;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CartServiceImplTest — Unit tests for CartServiceImpl
 *
 * Tests: add to cart, out-of-stock check, update quantity, clear cart
 * Uses Mockito to mock CartRepository and ProductRepository
 */
@DisplayName("CartServiceImpl Tests")
class CartServiceImplTest {

    @Mock private CartRepository    cartRepository;
    @Mock private ProductRepository productRepository;

    private CartService   cartService;
    private AutoCloseable mocks;

    private static final User USER = new User.Builder()
            .id(1L).name("Test").email("test@test.com")
            .passwordHash("hash").role(Role.USER).build();

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        cartService = new CartServiceImpl(cartRepository, productRepository);
        Session.getInstance().setCurrentUser(USER);
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        mocks.close();
    }

    @Test
    @DisplayName("addToCart() — successfully adds in-stock product")
    void testAddToCartSuccess() {
        Product product = new Product.Builder()
                .id(1L).categoryId(1L).name("Phone")
                .price(BigDecimal.valueOf(20000)).stockQty(10).build();
        Cart cart = new Cart.Builder()
                .id(1L).userId(1L).items(new ArrayList<>()).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.getOrCreateCart(1L)).thenReturn(cart);
        when(cartRepository.itemExists(1L, 1L)).thenReturn(false);

        assertDoesNotThrow(() -> cartService.addToCart(1L, 2));
        verify(cartRepository).addItem(eq(1L), any(CartItem.class));
    }

    @Test
    @DisplayName("addToCart() — throws ValidationException for out-of-stock product")
    void testAddToCartOutOfStock() {
        Product product = new Product.Builder()
                .id(1L).categoryId(1L).name("Phone")
                .price(BigDecimal.valueOf(20000)).stockQty(0).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(ValidationException.class,
            () -> cartService.addToCart(1L, 1),
            "Should throw for out-of-stock product"
        );
    }

    @Test
    @DisplayName("addToCart() — throws ValidationException for quantity > stock")
    void testAddToCartExceedsStock() {
        Product product = new Product.Builder()
                .id(1L).categoryId(1L).name("Phone")
                .price(BigDecimal.valueOf(20000)).stockQty(3).build();
        Cart cart = new Cart.Builder()
                .id(1L).userId(1L).items(new ArrayList<>()).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.getOrCreateCart(1L)).thenReturn(cart);
        when(cartRepository.itemExists(1L, 1L)).thenReturn(false);

        assertThrows(ValidationException.class,
            () -> cartService.addToCart(1L, 10),
            "Should throw when quantity exceeds available stock"
        );
    }

    @Test
    @DisplayName("addToCart() — throws ValidationException for zero quantity")
    void testAddToCartZeroQuantity() {
        assertThrows(ValidationException.class,
            () -> cartService.addToCart(1L, 0));
    }

    @Test
    @DisplayName("clearCart() — delegates to repository")
    void testClearCart() {
        Cart cart = new Cart.Builder()
                .id(1L).userId(1L).items(new ArrayList<>()).build();
        when(cartRepository.getOrCreateCart(1L)).thenReturn(cart);

        assertDoesNotThrow(() -> cartService.clearCart());
        verify(cartRepository).clearCart(1L);
    }
}
