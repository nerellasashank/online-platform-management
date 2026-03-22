package com.cognizant.review;

import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.NotFoundException;
import com.cognizant.common.exception.ValidationException;
import com.cognizant.order.Order;
import com.cognizant.order.OrderRepository;
import com.cognizant.order.OrderStatus;

import java.util.List;

/**
 * ReviewServiceImpl — Facade Pattern
 *
 * KEY BUSINESS RULE (derived from first principles):
 *   A customer can only review a product they actually purchased
 *   AND whose order has been DELIVERED.
 *   This prevents fake reviews and ensures honest feedback.
 *
 * VALIDATION CHAIN:
 *   1. User must be logged in
 *   2. Rating must be 1–5
 *   3. Order must exist and belong to this user
 *   4. Order status must be DELIVERED
 *   5. No duplicate review (same user + product + order)
 *
 * This class is IDENTICAL in V2.
 * In V3, it becomes its own microservice with its own DB schema.
 */
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository  orderRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository  = orderRepository;
    }

    @Override
    public Review addReview(Long productId, Long orderId, int rating, String comment) {
        User user = Session.getInstance().requireLogin();

        // 1. Validate rating range
        if (rating < 1 || rating > 5)
            throw new ValidationException("Rating must be between 1 and 5.");

        // 2. Load and validate the order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException(
                    "Order not found: " + orderId));

        // 3. Order must belong to the current user
        if (!order.getUserId().equals(user.getId()))
            throw new ValidationException(
                "You can only review products from your own orders.");

        // 4. Order must be DELIVERED — the core business rule
        if (order.getStatus() != OrderStatus.DELIVERED)
            throw new ValidationException(
                "You can only review a product after it has been delivered. " +
                "Current order status: " + order.getStatus());

        // 5. Check the product was actually in this order
        boolean productInOrder = order.getItems().stream()
                .anyMatch(item -> item.getProductId().equals(productId));
        if (!productInOrder)
            throw new ValidationException(
                "Product #" + productId + " was not part of Order #" + orderId);

        // 6. Prevent duplicate reviews
        if (reviewRepository.existsByUserAndProductAndOrder(
                user.getId(), productId, orderId))
            throw new ValidationException(
                "You have already reviewed this product for Order #" + orderId);

        // 7. Build and save the review
        Review review = new Review.Builder()
                .productId(productId)
                .userId(user.getId())
                .orderId(orderId)
                .rating(rating)
                .comment(comment != null ? comment.trim() : "")
                .build();

        Review saved = reviewRepository.save(review);
        System.out.println("[ReviewService] Review saved for Product #"
                + productId + " | Rating: " + rating + "/5");
        return saved;
    }

    @Override
    public List<Review> getProductReviews(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Override
    public List<Review> getMyReviews() {
        User user = Session.getInstance().requireLogin();
        return reviewRepository.findByUserId(user.getId());
    }

    @Override
    public double getAverageRating(Long productId) {
        return reviewRepository.getAverageRating(productId);
    }
}
