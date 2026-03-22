package com.cognizant.review;

import java.util.List;

/**
 * ReviewService — Interface (never changes across versions)
 */
public interface ReviewService {

    /**
     * Submits a review for a product tied to a specific delivered order.
     * Enforces: order must be DELIVERED, no duplicate reviews.
     */
    Review      addReview(Long productId, Long orderId, int rating, String comment);

    /**
     * Returns all reviews for a product with average rating.
     */
    List<Review> getProductReviews(Long productId);

    /**
     * Returns all reviews written by the logged-in user.
     */
    List<Review> getMyReviews();

    /**
     * Returns average star rating for a product (0.0 if no reviews).
     */
    double       getAverageRating(Long productId);
}
