package com.cognizant.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * PasswordUtil — SHA-256 password hashing
 *
 * WHY SHA-256 IN V1:
 *   No external libraries (BCrypt needs a dependency).
 *   SHA-256 is built into Java's java.security package.
 *   Sufficient for a CLI learning project.
 *
 * V2 UPGRADE NOTE:
 *   In V2, replace with BCrypt via Spring Security:
 *   BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
 *   String hash = encoder.encode(plainPassword);
 *   encoder.matches(plainPassword, storedHash);
 */
public class PasswordUtil {

    private PasswordUtil() {}

    /**
     * Hashes a plain-text password using SHA-256.
     * Returns a 64-character hex string.
     *
     * @param plainPassword the raw password entered by the user
     * @return 64-char hex SHA-256 hash
     */
    public static String hash(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(
                plainPassword.getBytes(StandardCharsets.UTF_8)
            );
            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param plainPassword  the password the user typed
     * @param storedHash     the hash stored in the database
     * @return true if they match
     */
    public static boolean verify(String plainPassword, String storedHash) {
        return hash(plainPassword).equals(storedHash);
    }
}
