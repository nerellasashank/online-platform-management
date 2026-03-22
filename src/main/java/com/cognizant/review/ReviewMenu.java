package com.cognizant.review;

import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

import java.util.List;

/**
 * ReviewMenu — CLI Menu for Review domain
 * V2 MIGRATION: Delete this. Replace with ReviewController.
 */
public class ReviewMenu {

    private final ReviewService reviewService;

    public ReviewMenu(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("Reviews");
            System.out.println("  1. Add a Review");
            System.out.println("  2. View Reviews for a Product");
            System.out.println("  3. View My Reviews");
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> addReview();
                    case 2 -> viewProductReviews();
                    case 3 -> viewMyReviews();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    private void addReview() {
        ConsoleUtil.printHeader("Add Review");
        System.out.println("  Note: You can only review products from DELIVERED orders.\n");

        Long productId = (long) ConsoleUtil.readPositiveInt("Enter Product ID");
        Long orderId   = (long) ConsoleUtil.readPositiveInt("Enter Order ID");
        int  rating    = 0;

        // Keep asking until valid rating
        while (rating < 1 || rating > 5) {
            rating = ConsoleUtil.readInt("Enter Rating (1-5)");
            if (rating < 1 || rating > 5)
                ConsoleUtil.printError("Rating must be between 1 and 5.");
        }

        String comment = ConsoleUtil.readOptionalString("Enter Comment");

        Review review = reviewService.addReview(productId, orderId, rating, comment);
        ConsoleUtil.printSuccess("Review submitted successfully!");
        System.out.println("  " + review.getStars() + "  — " + review.getComment());
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewProductReviews() {
        ConsoleUtil.printHeader("Product Reviews");
        Long productId = (long) ConsoleUtil.readPositiveInt("Enter Product ID");

        List<Review> reviews = reviewService.getProductReviews(productId);
        double avg = reviewService.getAverageRating(productId);

        System.out.printf("%n  Average Rating: %.1f/5.0  (%d review%s)%n%n",
                avg, reviews.size(), reviews.size() == 1 ? "" : "s");
        ConsoleUtil.printDivider();

        if (reviews.isEmpty()) {
            System.out.println("  No reviews yet for this product.");
        } else {
            reviews.forEach(System.out::println);
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewMyReviews() {
        ConsoleUtil.printHeader("My Reviews");
        List<Review> reviews = reviewService.getMyReviews();
        if (reviews.isEmpty()) {
            System.out.println("  You have not written any reviews yet.");
        } else {
            reviews.forEach(System.out::println);
        }
        ConsoleUtil.pressEnterToContinue();
    }
}
