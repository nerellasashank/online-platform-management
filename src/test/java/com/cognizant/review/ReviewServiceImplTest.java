package com.cognizant.review;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.Order;
import com.cognizant.order.OrderItem;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ReviewServiceImplTest — Unit tests for ReviewServiceImpl
 *
 * Tests: delivered-order-only rule, duplicate review, rating validation,
 *        product-not-in-order, wrong user's order
 */
@DisplayName("ReviewServiceImpl Tests")
class ReviewServiceImplTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private OrderRepository  orderRepository;

    private ReviewService reviewService;
    private AutoCloseable mocks;

    private static final User USER = new User.Builder()
            .id(1L).name("Customer").email("c@test.com")
            .passwordHash("hash").role(Role.USER).build();

    private OrderItem orderItem;
    private Order deliveredOrder;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        reviewService = new ReviewServiceImpl(reviewRepository, orderRepository);
        Session.getInstance().setCurrentUser(USER);

        orderItem = new OrderItem.Builder()
                .id(1L).orderId(10L).productId(5L)
                .productName("Phone").quantity(1)
                .unitPrice(BigDecimal.valueOf(20000)).build();

        deliveredOrder = new Order.Builder()
                .id(10L).userId(1L).status(OrderStatus.DELIVERED)
                .totalAmount(BigDecimal.valueOf(20000))
                .shippingAddress("addr").items(List.of(orderItem)).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        mocks.close();
    }

    // ── Success Tests ─────────────────────────────────────────────────

    @Test
    @DisplayName("addReview() — success for delivered order with valid inputs")
    void testAddReviewSuccess() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(deliveredOrder));
        when(reviewRepository.existsByUserAndProductAndOrder(1L, 5L, 10L))
            .thenReturn(false);

        Review saved = new Review.Builder()
                .id(1L).productId(5L).userId(1L).orderId(10L)
                .rating(5).comment("Excellent!").build();

        when(reviewRepository.save(any())).thenReturn(saved);

        Review result = reviewService.addReview(5L, 10L, 5, "Excellent!");

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(reviewRepository).save(any());
    }

    // ── Business Rule Tests ───────────────────────────────────────────

    @Test
    @DisplayName("addReview() — throws ValidationException for non-DELIVERED order")
    void testAddReviewNonDeliveredOrder() {
        Order pendingOrder = new Order.Builder()
                .id(10L).userId(1L).status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(20000))
                .shippingAddress("addr").items(List.of(orderItem)).build();

        when(orderRepository.findById(10L)).thenReturn(Optional.of(pendingOrder));

        assertThrows(ValidationException.class,
            () -> reviewService.addReview(5L, 10L, 4, "Good"),
            "Review must not be allowed for non-DELIVERED order"
        );
        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("addReview() — throws ValidationException for rating below 1")
    void testAddReviewRatingTooLow() {
        assertThrows(ValidationException.class,
            () -> reviewService.addReview(5L, 10L, 0, "Bad"),
            "Rating 0 must not be allowed"
        );
    }

    @Test
    @DisplayName("addReview() — throws ValidationException for rating above 5")
    void testAddReviewRatingTooHigh() {
        assertThrows(ValidationException.class,
            () -> reviewService.addReview(5L, 10L, 6, "Amazing"),
            "Rating 6 must not be allowed"
        );
    }

    @Test
    @DisplayName("addReview() — throws ValidationException for duplicate review")
    void testAddReviewDuplicate() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(deliveredOrder));
        when(reviewRepository.existsByUserAndProductAndOrder(1L, 5L, 10L))
            .thenReturn(true);

        assertThrows(ValidationException.class,
            () -> reviewService.addReview(5L, 10L, 4, "Great"),
            "Duplicate review must not be allowed"
        );
        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("addReview() — throws ValidationException if product not in order")
    void testAddReviewProductNotInOrder() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(deliveredOrder));

        // productId 99 was NOT in the order (order only has productId 5)
        assertThrows(ValidationException.class,
            () -> reviewService.addReview(99L, 10L, 4, "Great"),
            "Should not allow review for product not in the order"
        );
    }

    @Test
    @DisplayName("addReview() — throws ValidationException for another user's order")
    void testAddReviewOtherUserOrder() {
        Order otherOrder = new Order.Builder()
                .id(10L).userId(99L).status(OrderStatus.DELIVERED)
                .totalAmount(BigDecimal.valueOf(20000))
                .shippingAddress("addr").items(List.of(orderItem)).build();

        when(orderRepository.findById(10L)).thenReturn(Optional.of(otherOrder));

        assertThrows(ValidationException.class,
            () -> reviewService.addReview(5L, 10L, 5, "Good"),
            "User must not review products from another user's order"
        );
    }

    // ── Query Tests ───────────────────────────────────────────────────

    @Test
    @DisplayName("getProductReviews() — delegates to repository")
    void testGetProductReviews() {
        when(reviewRepository.findByProductId(5L)).thenReturn(List.of());
        List<Review> reviews = reviewService.getProductReviews(5L);
        assertNotNull(reviews);
        verify(reviewRepository).findByProductId(5L);
    }

    @Test
    @DisplayName("getAverageRating() — returns value from repository")
    void testGetAverageRating() {
        when(reviewRepository.getAverageRating(5L)).thenReturn(4.5);
        double avg = reviewService.getAverageRating(5L);
        assertEquals(4.5, avg);
    }
}
