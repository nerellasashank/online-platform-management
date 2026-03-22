package com.cognizant.review;

import java.util.List;
import java.util.Optional;

/**
 * ReviewRepository — Interface (never changes across versions)
 */
public interface ReviewRepository {
    Review           save(Review review);
    List<Review>     findByProductId(Long productId);
    List<Review>     findByUserId(Long userId);
    Optional<Review> findByUserAndProductAndOrder(Long userId, Long productId, Long orderId);
    boolean          existsByUserAndProductAndOrder(Long userId, Long productId, Long orderId);
    double           getAverageRating(Long productId);
}
