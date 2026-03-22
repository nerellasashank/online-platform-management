package com.cognizant.common.auth;

import com.cognizant.common.exception.ValidationException;

/**
 * Session — Singleton Pattern
 *
 * WHY SINGLETON:
 *   Only one user can be logged in at a time in this CLI app.
 *   Every service that needs to know "who is doing this?" calls
 *   Session.getInstance().getCurrentUser().
 *   If two Session objects existed, one service might see a
 *   different user than another — that is a security bug.
 *
 * USAGE IN SERVICES:
 *   // Check login before any protected operation:
 *   User currentUser = Session.getInstance().requireLogin();
 *
 *   // Check role before admin operations:
 *   Session.getInstance().requireRole(Role.ADMIN);
 *
 * V2 MIGRATION NOTE:
 *   In V2, Session is replaced by Spring Security's SecurityContextHolder.
 *   SecurityContextHolder.getContext().getAuthentication().getPrincipal()
 *   This class is deleted in V2.
 */
public class Session {

    // ── Singleton instance ────────────────────────────────────────────
    private static volatile Session instance;

    // The currently logged-in user — null if no one is logged in
    private User currentUser;

    // ── Private Constructor ───────────────────────────────────────────
    private Session() {}

    // ── getInstance ───────────────────────────────────────────────────
    public static Session getInstance() {
        if (instance == null) {
            synchronized (Session.class) {
                if (instance == null) {
                    instance = new Session();
                }
            }
        }
        return instance;
    }

    // ── State Management ──────────────────────────────────────────────

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Returns the logged-in user, or throws if no one is logged in.
     * Use this at the start of any protected service method.
     *
     * @throws ValidationException if no user is logged in
     */
    public User requireLogin() {
        if (currentUser == null) {
            throw new ValidationException("You must be logged in to perform this action.");
        }
        return currentUser;
    }

    /**
     * Checks that the logged-in user has the required role.
     * Use this at the start of admin/manager-only operations.
     *
     * @throws ValidationException if not logged in or wrong role
     */
    public void requireRole(Role requiredRole) {
        User user = requireLogin();
        if (user.getRole() != requiredRole) {
            throw new ValidationException(
                "Access denied. Required role: " + requiredRole +
                ". Your role: " + user.getRole());
        }
    }

    /**
     * Clears the current session (logout).
     */
    public void clear() {
        this.currentUser = null;
    }
}
