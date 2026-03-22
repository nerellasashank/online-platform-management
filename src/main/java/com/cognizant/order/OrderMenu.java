package com.cognizant.order;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

import java.util.List;

/**
 * OrderMenu — CLI Menu for Order domain
 *
 * Calls OrderService only — never touches repository or JDBC.
 * V2 MIGRATION: Delete this file. Replace with OrderController (@RestController).
 */
public class OrderMenu {

    private final OrderService orderService;

    public OrderMenu(OrderService orderService) {
        this.orderService = orderService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("Order Management");
            System.out.println("  1. Place Order (checkout cart)");
            System.out.println("  2. View My Orders");
            System.out.println("  3. View Order Details");
            System.out.println("  4. Cancel Order");
            if (Session.getInstance().getCurrentUser() != null &&
                    Session.getInstance().getCurrentUser().getRole() == Role.ADMIN) {
                System.out.println("  5. View All Orders (Admin)");
            }
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> placeOrder();
                    case 2 -> viewMyOrders();
                    case 3 -> viewOrderDetails();
                    case 4 -> cancelOrder();
                    case 5 -> viewAllOrders();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice. Please try again.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    // ── Menu Actions ──────────────────────────────────────────────────

    private void placeOrder() {
        ConsoleUtil.printHeader("Place Order");
        String address = ConsoleUtil.readString("Enter shipping address");
        Order order = orderService.placeOrder(address);
        ConsoleUtil.printSuccess("Order placed successfully!");
        printOrderSummary(order);
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewMyOrders() {
        ConsoleUtil.printHeader("My Orders");
        List<Order> orders = orderService.getMyOrders();
        if (orders.isEmpty()) {
            System.out.println("  You have no orders yet.");
        } else {
            System.out.printf("  %-6s %-14s %-12s %s%n",
                    "ID", "Date", "Status", "Total");
            ConsoleUtil.printDivider();
            orders.forEach(o -> System.out.printf("  %-6d %-14s %-12s ₹%.2f%n",
                    o.getId(),
                    o.getCreatedAt() != null ? o.getCreatedAt().toLocalDate() : "",
                    o.getStatus(),
                    o.getTotalAmount()));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewOrderDetails() {
        ConsoleUtil.printHeader("Order Details");
        Long orderId = (long) ConsoleUtil.readPositiveInt("Enter Order ID");
        orderService.getOrderById(orderId).ifPresentOrElse(
            order -> {
                printOrderSummary(order);
                System.out.println("\n  Items:");
                ConsoleUtil.printDivider();
                order.getItems().forEach(System.out::println);
                ConsoleUtil.printDivider();
                System.out.printf("  Total: ₹%.2f%n", order.getTotalAmount());
            },
            () -> ConsoleUtil.printError("Order not found: " + orderId)
        );
        ConsoleUtil.pressEnterToContinue();
    }

    private void cancelOrder() {
        ConsoleUtil.printHeader("Cancel Order");
        Long orderId = (long) ConsoleUtil.readPositiveInt("Enter Order ID to cancel");
        if (ConsoleUtil.readConfirmation("Are you sure you want to cancel Order #" + orderId)) {
            orderService.cancelOrder(orderId);
            ConsoleUtil.printSuccess("Order #" + orderId + " has been cancelled.");
        } else {
            ConsoleUtil.printInfo("Cancellation aborted.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewAllOrders() {
        ConsoleUtil.printHeader("All Orders (Admin View)");
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("  No orders in the system.");
        } else {
            System.out.printf("  %-6s %-8s %-14s %-12s %s%n",
                    "ID", "UserID", "Date", "Status", "Total");
            ConsoleUtil.printDivider();
            orders.forEach(o -> System.out.printf("  %-6d %-8d %-14s %-12s ₹%.2f%n",
                    o.getId(), o.getUserId(),
                    o.getCreatedAt() != null ? o.getCreatedAt().toLocalDate() : "",
                    o.getStatus(), o.getTotalAmount()));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private void printOrderSummary(Order order) {
        ConsoleUtil.printDivider();
        System.out.printf("  Order ID    : #%d%n", order.getId());
        System.out.printf("  Status      : %s%n", order.getStatus());
        System.out.printf("  Total       : ₹%.2f%n", order.getTotalAmount());
        System.out.printf("  Ship To     : %s%n", order.getShippingAddress());
        System.out.printf("  Date        : %s%n",
                order.getCreatedAt() != null ? order.getCreatedAt().toLocalDate() : "");
        ConsoleUtil.printDivider();
    }
}
