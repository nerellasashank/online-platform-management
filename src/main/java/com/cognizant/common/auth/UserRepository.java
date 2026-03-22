package com.cognizant.common.auth;

import java.util.Optional;

/**
 * UserRepository — Repository Pattern Interface
 *
 * This interface defines the contract for user data access.
 * AuthServiceImpl depends on this interface, NOT on the JDBC impl.
 *
 * V2 MIGRATION: Create UserRepositoryJpaImpl implementing this same interface.
 * The AuthServiceImpl never changes.
 */
public interface UserRepository {

    /**
     * Saves a new user to the database.
     * @return the saved user with generated id
     */
    User save(User user);

    /**
     * Finds a user by email address.
     * Used during login to look up the account.
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by their primary key.
     */
    Optional<User> findById(Long id);

    /**
     * Checks if an email is already registered.
     */
    boolean existsByEmail(String email);
}
