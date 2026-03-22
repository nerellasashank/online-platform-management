package com.cognizant.common.auth;

/**
 * AuthService — Interface for authentication operations
 *
 * The CLI AuthMenu calls only this interface.
 * V2 REST controller will also call only this interface.
 * The implementation (JDBC or Spring Security) is hidden.
 */
public interface AuthService {

    /**
     * Registers a new customer account.
     * @throws com.cognizant.common.exception.ValidationException if email already exists
     * @return the newly created User
     */
    User register(String name, String email, String password);

    /**
     * Authenticates a user with email and password.
     * Stores the authenticated user in Session on success.
     * @throws com.cognizant.common.exception.ValidationException if credentials are wrong
     * @return the authenticated User
     */
    User login(String email, String password);

    /**
     * Logs out the current user by clearing the Session.
     */
    void logout();
}
