package com.cognizant.cart;

import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

import java.util.List;

/**
 * CartMenu — CLI Menu for Cart domain
 * V2 MIGRATION: Delete this. Replace with CartController (@RestController).
 */
public class CartMenu {

    private final CartService cartService;

    public CartMenu(CartService cartService) {
        this.cartService = cartService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("My Cart");
            System.out.println("  1. View Cart");
            System.out.println("  2. Add Product to Cart");
            System.out.println("  3. Update Item Quantity");
            System.out.println("  4. Remove Item from Cart");
            System.out.println("  5. Clear Cart");
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> viewCart();
                    case 2 -> addToCart();
                    case 3 -> updateQuantity();
                    case 4 -> removeItem();
                    case 5 -> clearCart();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    private void viewCart() {
        ConsoleUtil.printHeader("Your Cart");
        Cart cart = cartService.getMyCart();

        if (cart.isEmpty()) {
            System.out.println("  Your cart is empty.");
            System.out.println("  Go to Products → Browse to add items.");
        } else {
            List<CartItem> items = cart.getItems();
            System.out.printf("  %-5s %-30s %-6s %-12s %s%n",
                    "PID", "Product", "Qty", "Unit Price", "Subtotal");
            ConsoleUtil.printDivider();
            items.forEach(System.out::println);
            ConsoleUtil.printDivider();
            System.out.printf("  %50s TOTAL: ₹%.2f%n", "", cart.getTotal());
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void addToCart() {
        ConsoleUtil.printHeader("Add to Cart");
        Long productId = (long) ConsoleUtil.readPositiveInt("Enter Product ID");
        int  quantity  = ConsoleUtil.readPositiveInt("Enter Quantity");
        cartService.addToCart(productId, quantity);
        ConsoleUtil.printSuccess("Added to cart successfully.");
        ConsoleUtil.pressEnterToContinue();
    }

    private void updateQuantity() {
        ConsoleUtil.printHeader("Update Quantity");
        viewCartSummary();
        Long productId  = (long) ConsoleUtil.readPositiveInt("Enter Product ID");
        int  newQuantity = ConsoleUtil.readPositiveInt("Enter New Quantity");
        cartService.updateQuantity(productId, newQuantity);
        ConsoleUtil.printSuccess("Quantity updated.");
        ConsoleUtil.pressEnterToContinue();
    }

    private void removeItem() {
        ConsoleUtil.printHeader("Remove from Cart");
        viewCartSummary();
        Long productId = (long) ConsoleUtil.readPositiveInt("Enter Product ID to remove");
        if (ConsoleUtil.readConfirmation("Remove this item from cart")) {
            cartService.removeFromCart(productId);
            ConsoleUtil.printSuccess("Item removed from cart.");
        } else {
            ConsoleUtil.printInfo("Remove cancelled.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void clearCart() {
        ConsoleUtil.printHeader("Clear Cart");
        if (ConsoleUtil.readConfirmation("Are you sure you want to clear your entire cart")) {
            cartService.clearCart();
            ConsoleUtil.printSuccess("Cart cleared.");
        } else {
            ConsoleUtil.printInfo("Clear cancelled.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewCartSummary() {
        Cart cart = cartService.getMyCart();
        if (!cart.isEmpty()) {
            System.out.println("  Current cart items:");
            cart.getItems().forEach(System.out::println);
            ConsoleUtil.printDivider();
        }
    }
}
