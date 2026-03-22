package com.cognizant.common.util;

import java.util.Scanner;

/**
 * ConsoleUtil — CLI input/output utilities
 *
 * WHY THIS EXISTS:
 *   Every menu class needs to print headers, read input, and
 *   show dividers. Without this util, that code is duplicated
 *   in every Menu class (7 menus × same boilerplate = mess).
 *   ConsoleUtil centralises it.
 *
 * V2 MIGRATION NOTE:
 *   This entire class is deleted in V2.
 *   All Menu classes are deleted and replaced by @RestController classes.
 *   No Scanner, no System.out — HTTP request/response replaces all of it.
 */
public class ConsoleUtil {

    // Single Scanner for the whole application — reads System.in
    // Shared here so we don't open multiple Scanners on the same stream
    private static final Scanner scanner = new Scanner(System.in);

    private ConsoleUtil() {}

    // ── Output Helpers ────────────────────────────────────────────────

    /**
     * Prints a bold section header with divider lines.
     * Example output:
     *   ============================================================
     *    PRODUCT CATALOG
     *   ============================================================
     */
    public static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + title.toUpperCase());
        System.out.println("=".repeat(60));
    }

    /**
     * Prints a thin divider line.
     */
    public static void printDivider() {
        System.out.println("-".repeat(60));
    }

    /**
     * Prints a blank line for spacing.
     */
    public static void printBlank() {
        System.out.println();
    }

    /**
     * Prints a success message with [OK] prefix.
     */
    public static void printSuccess(String message) {
        System.out.println("\n[OK] " + message);
    }

    /**
     * Prints an error message with [ERROR] prefix.
     */
    public static void printError(String message) {
        System.err.println("\n[ERROR] " + message);
    }

    /**
     * Prints an info message with [INFO] prefix.
     */
    public static void printInfo(String message) {
        System.out.println("[INFO] " + message);
    }

    // ── Input Helpers ─────────────────────────────────────────────────

    /**
     * Prompts the user and reads a trimmed String.
     * Keeps asking until a non-empty value is entered.
     *
     * @param prompt the message shown to the user
     * @return non-empty trimmed input string
     */
    public static String readString(String prompt) {
        String input;
        do {
            System.out.print(prompt + ": ");
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("  Input cannot be empty. Please try again.");
            }
        } while (input.isEmpty());
        return input;
    }

    /**
     * Prompts the user and reads a String.
     * Allows empty input (optional fields).
     */
    public static String readOptionalString(String prompt) {
        System.out.print(prompt + " (press Enter to skip): ");
        return scanner.nextLine().trim();
    }

    /**
     * Prompts the user and reads an integer.
     * Keeps asking until a valid integer is entered.
     *
     * @param prompt the message shown to the user
     * @return valid integer
     */
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    /**
     * Prompts the user and reads a positive integer (greater than 0).
     */
    public static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("  Value must be greater than 0.");
        }
    }

    /**
     * Prompts the user and reads a double.
     * Keeps asking until a valid double is entered.
     */
    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid decimal number.");
            }
        }
    }

    /**
     * Reads a menu choice integer.
     * Does not validate range — callers handle invalid choice via switch default.
     */
    public static int readMenuChoice() {
        System.out.print("\nEnter your choice: ");
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // invalid choice — handled by switch default
        }
    }

    /**
     * Reads a yes/no confirmation from the user.
     *
     * @param prompt the question to ask
     * @return true if user enters y/Y/yes, false otherwise
     */
    public static boolean readConfirmation(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    /**
     * Pauses execution and waits for the user to press Enter.
     * Used at the end of menu actions before returning to the menu.
     */
    public static void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
