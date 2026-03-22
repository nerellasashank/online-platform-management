package com.cognizant.app;

import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

/**
 * MainMenu — Top-level CLI router
 *
 * FLOW:
 *   App starts → MainMenu shows Login/Register
 *   After login → Role-based menu displayed
 *   Logout → Back to Login/Register screen
 *
 * ROLES:
 *   USER    → Products, Cart, Orders, Payment, Shipping, Reviews
 *   ADMIN   → All above + Admin-only product/order management
 *   MANAGER → All above + Shipment status updates
 *
 * V2 MIGRATION: Delete this entire file.
 *   Replace with Spring Security login filter + @RestController endpoints.
 *   Role-based access becomes @PreAuthorize("hasRole('ADMIN')") annotations.
 */
public class MainMenu {

    private final AppContext ctx;

    public MainMenu(AppContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Application entry — runs until user explicitly exits.
     */
    public void run() {
        printWelcomeBanner();

        boolean running = true;
        while (running) {
            if (!Session.getInstance().isLoggedIn()) {
                running = showGuestMenu();
            } else {
                showAuthenticatedMenu();
            }
        }

        System.out.println("\n  Thank you for using Online Shopping Platform.");
        System.out.println("  Goodbye!\n");
    }

    // ── Guest Menu (before login) ─────────────────────────────────────

    private boolean showGuestMenu() {
        ConsoleUtil.printHeader("Welcome — Please Login or Register");
        System.out.println("  1. Login");
        System.out.println("  2. Register");
        System.out.println("  0. Exit");

        int choice = ConsoleUtil.readMenuChoice();
        System.out.println();

        try {
            return switch (choice) {
                case 1  -> { doLogin();    yield true; }
                case 2  -> { doRegister(); yield true; }
                case 0  -> false;
                default -> { ConsoleUtil.printError("Invalid choice."); yield true; }
            };
        } catch (AppException e) {
            ConsoleUtil.printError(e.getMessage());
            ConsoleUtil.pressEnterToContinue();
            return true;
        }
    }

    // ── Authenticated Menu (after login) ─────────────────────────────

    private void showAuthenticatedMenu() {
        User user = Session.getInstance().getCurrentUser();

        boolean loggedIn = true;
        while (loggedIn && Session.getInstance().isLoggedIn()) {
            ConsoleUtil.printHeader("Main Menu  —  " +
                user.getName() + "  [" + user.getRole() + "]");

            System.out.println("  1. Products");
            System.out.println("  2. My Cart");
            System.out.println("  3. My Orders");
            System.out.println("  4. Payments");
            System.out.println("  5. Shipping & Tracking");
            System.out.println("  6. Reviews");
            System.out.println("  7. Logout");
            System.out.println("  0. Exit");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> ctx.productMenu.show();
                    case 2 -> ctx.cartMenu.show();
                    case 3 -> ctx.orderMenu.show();
                    case 4 -> ctx.paymentMenu.show();
                    case 5 -> ctx.shippingMenu.show();
                    case 6 -> ctx.reviewMenu.show();
                    case 7 -> {
                        ctx.authService.logout();
                        ConsoleUtil.printSuccess("Logged out successfully.");
                        loggedIn = false;
                    }
                    case 0 -> {
                        ctx.authService.logout();
                        Session.getInstance().clear();
                        loggedIn = false;
                        // Signal outer loop to exit
                        System.exit(0);
                    }
                    default -> ConsoleUtil.printError("Invalid choice. Please try again.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    // ── Auth Actions ──────────────────────────────────────────────────

    private void doLogin() {
        ConsoleUtil.printHeader("Login");
        String email    = ConsoleUtil.readString("Email");
        String password = ConsoleUtil.readString("Password");
        User user = ctx.authService.login(email, password);
        ConsoleUtil.printSuccess("Welcome back, " + user.getName() + "!");
        ConsoleUtil.pressEnterToContinue();
    }

    private void doRegister() {
        ConsoleUtil.printHeader("Register");
        String name     = ConsoleUtil.readString("Full Name");
        String email    = ConsoleUtil.readString("Email");
        String password = ConsoleUtil.readString("Password (min 6 characters)");
        User user = ctx.authService.register(name, email, password);
        ConsoleUtil.printSuccess("Account created! Welcome, " + user.getName() + ".");
        ConsoleUtil.printInfo("Please login to continue.");
        ConsoleUtil.pressEnterToContinue();
    }

    // ── Welcome Banner ────────────────────────────────────────────────

    private void printWelcomeBanner() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("      ONLINE SHOPPING PLATFORM  —  v1.0");
        System.out.println("      Powered by Java 17 + JDBC + MySQL");
        System.out.println("      com.cognizant");
        System.out.println("=".repeat(60));
    }
}
