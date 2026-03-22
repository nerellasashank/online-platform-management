package com.cognizant.review;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ReviewRepositoryImplTest — Integration tests for ReviewRepositoryImpl
 *
 * REQUIREMENT: MySQL running. Order must be DELIVERED.
 *              Product and User must exist in DB.
 *              Run after ShipmentRepositoryImplTest.
 */
@DisplayName("ReviewRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReviewRepositoryImplTest {

    private static ReviewRepository reviewRepository;
    private static Connection       connection;
    private static Long             testReviewId;

    private static final Long TEST_PRODUCT_ID = 1L;
    private static final Long TEST_USER_ID    = 3L;
    private static final Long TEST_ORDER_ID   = 1L;

    @BeforeAll
    static void setUpAll() {
        connection      = DBConnection.getInstance().getConnection();
        reviewRepository = new ReviewRepositoryImpl(connection);
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("save() — creates review and returns with ID")
    void testSaveReview() {
        Review review = new Review.Builder()
                .productId(TEST_PRODUCT_ID)
                .userId(TEST_USER_ID)
                .orderId(TEST_ORDER_ID)
                .rating(5)
                .comment("Excellent product! Very happy with the purchase.")
                .build();

        Review saved = reviewRepository.save(review);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals(5, saved.getRating());
        assertEquals(TEST_PRODUCT_ID, saved.getProductId());

        testReviewId = saved.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("findByProductId() — returns reviews with user and product names")
    void testFindByProductId() {
        List<Review> reviews = reviewRepository.findByProductId(TEST_PRODUCT_ID);
        assertNotNull(reviews);
        assertFalse(reviews.isEmpty());
        reviews.forEach(r -> {
            assertNotNull(r.getProductName(), "Product name should be joined");
            assertNotNull(r.getUserName(),    "User name should be joined");
        });
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("findByUserId() — returns reviews written by user")
    void testFindByUserId() {
        List<Review> reviews = reviewRepository.findByUserId(TEST_USER_ID);
        assertNotNull(reviews);
        assertFalse(reviews.isEmpty());
        reviews.forEach(r ->
            assertEquals(TEST_USER_ID, r.getUserId()));
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("existsByUserAndProductAndOrder() — returns true for existing review")
    void testExistsByUserAndProductAndOrder() {
        assertTrue(reviewRepository.existsByUserAndProductAndOrder(
            TEST_USER_ID, TEST_PRODUCT_ID, TEST_ORDER_ID),
            "Should return true for existing review"
        );
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("existsByUserAndProductAndOrder() — returns false for non-existing review")
    void testNotExistsByUserAndProductAndOrder() {
        assertFalse(reviewRepository.existsByUserAndProductAndOrder(
            TEST_USER_ID, 9999L, TEST_ORDER_ID),
            "Should return false for non-existing review"
        );
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("getAverageRating() — returns valid average between 1.0 and 5.0")
    void testGetAverageRating() {
        double avg = reviewRepository.getAverageRating(TEST_PRODUCT_ID);
        assertTrue(avg >= 1.0 && avg <= 5.0,
            "Average rating must be between 1.0 and 5.0");
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("findByUserAndProductAndOrder() — returns the correct review")
    void testFindByUserAndProductAndOrder() {
        Optional<Review> result = reviewRepository.findByUserAndProductAndOrder(
            TEST_USER_ID, TEST_PRODUCT_ID, TEST_ORDER_ID);
        assertTrue(result.isPresent());
        assertEquals(TEST_USER_ID,    result.get().getUserId());
        assertEquals(TEST_PRODUCT_ID, result.get().getProductId());
        assertEquals(TEST_ORDER_ID,   result.get().getOrderId());
    }
}
