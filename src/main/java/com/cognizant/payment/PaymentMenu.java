package com.cognizant.payment;

import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

/**
 * PaymentMenu — CLI Menu for Payment domain
 * V2 MIGRATION: Delete this. Replace with PaymentController.
 */
public class PaymentMenu {

    private final PaymentService paymentService;

    public PaymentMenu(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("Payment");
            System.out.println("  1. Pay for an Order");
            System.out.println("  2. View My Payment History");
            System.out.println("  3. Check Payment Status for an Order");
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> processPayment();
                    case 2 -> viewPaymentHistory();
                    case 3 -> checkPaymentStatus();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    private void processPayment() {
        ConsoleUtil.printHeader("Process Payment");
        Long orderId = (long) ConsoleUtil.readPositiveInt("Enter Order ID to pay");

        System.out.println("\n  Select Payment Method:");
        System.out.println("  1. Credit Card");
        System.out.println("  2. UPI");
        System.out.println("  3. Cash on Delivery");

        int methodChoice = ConsoleUtil.readMenuChoice();
        PaymentMethod method = switch (methodChoice) {
            case 1 -> PaymentMethod.CREDIT_CARD;
            case 2 -> PaymentMethod.UPI;
            case 3 -> PaymentMethod.CASH_ON_DELIVERY;
            default -> throw new AppException("Invalid payment method selected.");
        };

        Payment payment = paymentService.processPayment(orderId, method);
        ConsoleUtil.printSuccess("Payment successful!");
        System.out.printf("  Transaction Ref : %s%n", payment.getTransactionRef());
        System.out.printf("  Amount Paid     : ₹%.2f%n", payment.getAmount());
        System.out.printf("  Method          : %s%n", payment.getPaymentMethod());
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewPaymentHistory() {
        ConsoleUtil.printHeader("My Payment History");
        var payments = paymentService.getMyPayments();
        if (payments.isEmpty()) {
            System.out.println("  No payment history found.");
        } else {
            payments.forEach(System.out::println);
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void checkPaymentStatus() {
        ConsoleUtil.printHeader("Payment Status");
        Long orderId = (long) ConsoleUtil.readPositiveInt("Enter Order ID");
        paymentService.getPaymentByOrder(orderId).ifPresentOrElse(
            p -> {
                System.out.println("  " + p);
                System.out.printf("  Transaction Ref : %s%n", p.getTransactionRef());
                System.out.printf("  Paid At         : %s%n",
                        p.getPaidAt() != null ? p.getPaidAt() : "Pending");
            },
            () -> ConsoleUtil.printInfo("No payment found for Order #" + orderId)
        );
        ConsoleUtil.pressEnterToContinue();
    }
}
