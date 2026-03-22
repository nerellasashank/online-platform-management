package com.cognizant.common.auth;

import com.cognizant.common.exception.ValidationException;
import com.cognizant.common.util.PasswordUtil;

/**
 * AuthServiceImpl — Facade Pattern
 *
 * Implements AuthService. Coordinates:
 *   - Input validation
 *   - Password hashing via PasswordUtil
 *   - User persistence via UserRepository
 *   - Session management via Session singleton
 *
 * The CLI menu calls this. It never calls UserRepository directly.
 * This class is unchanged in V2 — only the controller calling it changes.
 */
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User register(String name, String email, String password) {
        // ── Validate inputs ────────────────────────────────────────
        if (name == null || name.isBlank())
            throw new ValidationException("Name cannot be empty.");
        if (email == null || !email.contains("@"))
            throw new ValidationException("Please enter a valid email address.");
        if (password == null || password.length() < 6)
            throw new ValidationException("Password must be at least 6 characters.");

        // ── Check duplicate email ──────────────────────────────────
        if (userRepository.existsByEmail(email.toLowerCase())) {
            throw new ValidationException(
                "Email already registered: " + email + ". Please login.");
        }

        // ── Build and save user ────────────────────────────────────
        User newUser = new User.Builder()
                .name(name.trim())
                .email(email.toLowerCase().trim())
                .passwordHash(PasswordUtil.hash(password))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(newUser);
        System.out.println("[AuthService] Registered: " + savedUser.getEmail());
        return savedUser;
    }

    @Override
    public User login(String email, String password) {
        // ── Find user by email ─────────────────────────────────────
        User user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new ValidationException(
                    "No account found for: " + email));

        // ── Verify password ────────────────────────────────────────
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new ValidationException("Incorrect password. Please try again.");
        }

        // ── Store in Session ───────────────────────────────────────
        Session.getInstance().setCurrentUser(user);
        System.out.println("[AuthService] Logged in: " + user.getName()
            + " [" + user.getRole() + "]");
        return user;
    }

    @Override
    public void logout() {
        User current = Session.getInstance().getCurrentUser();
        if (current != null) {
            System.out.println("[AuthService] Logged out: " + current.getName());
        }
        Session.getInstance().clear();
    }
}
