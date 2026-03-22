package com.cognizant.order;

import com.cognizant.cart.Cart;
import com.cognizant.cart.CartItem;
import com.cognizant.cart.CartRepository;
import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.event.EventBus;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.product.Product;
import com.cognizant.product.ProductRepository;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OrderServiceImplTest — Unit tests for OrderServiceImpl
 *
 * Tests: placeOrder success, empty cart, missing address, cancel
 */
@DisplayName("OrderServiceImpl Tests")
class OrderServiceImplTest {

    @Mock private OrderRepository   orderRepository;
    @Mock private CartRepository    cartRepository;
    @Mock private ProductRepository productRepository;

    private OrderServiceImpl orderService;
    private AutoCloseable    mocks;

    private static final User USER = new User.Builder()
            .id(1L).name("Customer").email("c@test.com")
            .passwordHash("hash").role(Role.USER).build();

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        orderService = new OrderServiceImpl(
            orderRepository, cartRepository, productRepository);
        Session.getInstance().setCurrentUser(USER);
        EventBus.getInstance().clearAll();
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        EventBus.getInstance().clearAll();
        mocks.close();
    }

    @Test
    @DisplayName("placeOrder() — success with valid cart and address")
    void testPlaceOrderSuccess() {
        CartItem item = new CartItem.Builder()
                .cartId(1L).productId(1L).productName("Phone")
                .quantity(1).unitPrice(BigDecimal.valueOf(20000)).build();

        Cart cart = new Cart.Builder()
                .id(1L).userId(1L).items(List.of(item)).build();

        Product product = new Product.Builder()
                .id(1L).categoryId(1L).name("Phone")
                .price(BigDecimal.valueOf(20000)).stockQty(5).build();

        Order savedOrder = new Order.Builder()
                .id(100L).userId(1L).status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(20000))
                .shippingAddress("123 Main Street").items(List.of()).build();

        when(cartRepository.getOrCreateCart(1L)).thenReturn(cart);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any())).thenReturn(savedOrder);

        Order result = orderService.placeOrder("123 Main Street");

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(cartRepository).clearCart(1L);
        verify(orderRepository).save(any());
    }

    @Test
    @DisplayName("placeOrder() — throws ValidationException for empty cart")
    void testPlaceOrderEmptyCart() {
        Cart emptyCart = new Cart.Builder()
                .id(1L).userId(1L).items(new ArrayList<>()).build();
        when(cartRepository.getOrCreateCart(1L)).thenReturn(emptyCart);

        assertThrows(ValidationException.class,
            () -> orderService.placeOrder("123 Main Street"),
            "Empty cart should not allow order placement"
        );
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("placeOrder() — throws ValidationException for blank address")
    void testPlaceOrderBlankAddress() {
        CartItem item = new CartItem.Builder()
                .cartId(1L).productId(1L).productName("Phone")
                .quantity(1).unitPrice(BigDecimal.valueOf(20000)).build();
        Cart cart = new Cart.Builder()
                .id(1L).userId(1L).items(List.of(item)).build();
        when(cartRepository.getOrCreateCart(1L)).thenReturn(cart);

        assertThrows(ValidationException.class,
            () -> orderService.placeOrder(""),
            "Blank shipping address should throw"
        );
    }

    @Test
    @DisplayName("cancelOrder() — throws ValidationException for non-PENDING order")
    void testCancelNonPendingOrder() {
        Order confirmedOrder = new Order.Builder()
                .id(1L).userId(1L).status(OrderStatus.CONFIRMED)
                .totalAmount(BigDecimal.valueOf(1000))
                .shippingAddress("addr").build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(confirmedOrder));

        assertThrows(ValidationException.class,
            () -> orderService.cancelOrder(1L),
            "Cannot cancel a CONFIRMED order"
        );
    }
}
