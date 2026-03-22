package com.cognizant.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PasswordUtilTest — Unit tests for PasswordUtil
 *
 * Tests: hashing correctness, verification, case sensitivity
 * Type : Pure unit test — no mocks, no DB needed
 */
@DisplayName("PasswordUtil Tests")
class PasswordUtilTest {

    @Test
    @DisplayName("hash() should return 64-character hex string")
    void testHashLength() {
        String hash = PasswordUtil.hash("testPassword");
        assertNotNull(hash);
        assertEquals(64, hash.length(),
            "SHA-256 hash should always be 64 hex characters");
    }

    @Test
    @DisplayName("hash() same input always produces same output")
    void testHashIsDeterministic() {
        String hash1 = PasswordUtil.hash("myPassword123");
        String hash2 = PasswordUtil.hash("myPassword123");
        assertEquals(hash1, hash2,
            "Same input must always produce same hash");
    }

    @Test
    @DisplayName("hash() different inputs produce different hashes")
    void testDifferentInputsDifferentHashes() {
        String hash1 = PasswordUtil.hash("password1");
        String hash2 = PasswordUtil.hash("password2");
        assertNotEquals(hash1, hash2,
            "Different passwords must produce different hashes");
    }

    @Test
    @DisplayName("hash() is case-sensitive")
    void testHashIsCaseSensitive() {
        String lower = PasswordUtil.hash("password");
        String upper = PasswordUtil.hash("Password");
        assertNotEquals(lower, upper,
            "Password hashing must be case-sensitive");
    }

    @Test
    @DisplayName("verify() returns true for correct password")
    void testVerifyCorrectPassword() {
        String hash = PasswordUtil.hash("admin123");
        assertTrue(PasswordUtil.verify("admin123", hash),
            "verify() must return true for correct password");
    }

    @Test
    @DisplayName("verify() returns false for wrong password")
    void testVerifyWrongPassword() {
        String hash = PasswordUtil.hash("admin123");
        assertFalse(PasswordUtil.verify("wrongPassword", hash),
            "verify() must return false for incorrect password");
    }

    @Test
    @DisplayName("verify() returns false for empty password against valid hash")
    void testVerifyEmptyPassword() {
        String hash = PasswordUtil.hash("admin123");
        assertFalse(PasswordUtil.verify("", hash),
            "verify() must return false for empty password");
    }
}
