package com.cognizant.common.auth;

import java.time.LocalDateTime;

/**
 * User — Model class with Builder pattern
 *
 * WHY BUILDER:
 *   User has many fields, not all set at once.
 *   Registration sets name/email/password.
 *   DB fetch sets id/createdAt as well.
 *   Builder makes construction readable and safe.
 *
 * V2 NOTE: Add @Entity, @Table(name="users") annotations here.
 */
public class User {

    private final Long          id;
    private final String        name;
    private final String        email;
    private final String        passwordHash;
    private final Role          role;
    private final boolean       isActive;
    private final LocalDateTime createdAt;

    // Private constructor — only Builder can call this
    private User(Builder builder) {
        this.id           = builder.id;
        this.name         = builder.name;
        this.email        = builder.email;
        this.passwordHash = builder.passwordHash;
        this.role         = builder.role;
        this.isActive     = builder.isActive;
        this.createdAt    = builder.createdAt;
    }

    // ── Getters ───────────────────────────────────────────────────────
    public Long          getId()           { return id; }
    public String        getName()         { return name; }
    public String        getEmail()        { return email; }
    public String        getPasswordHash() { return passwordHash; }
    public Role          getRole()         { return role; }
    public boolean       isActive()        { return isActive; }
    public LocalDateTime getCreatedAt()    { return createdAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name=" + name +
               ", email=" + email + ", role=" + role + "}";
    }

    // ── Builder ───────────────────────────────────────────────────────
    public static class Builder {
        private Long          id;
        private String        name;
        private String        email;
        private String        passwordHash;
        private Role          role        = Role.USER;
        private boolean       isActive    = true;
        private LocalDateTime createdAt   = LocalDateTime.now();

        public Builder id(Long id)                   { this.id = id; return this; }
        public Builder name(String name)             { this.name = name; return this; }
        public Builder email(String email)           { this.email = email; return this; }
        public Builder passwordHash(String hash)     { this.passwordHash = hash; return this; }
        public Builder role(Role role)               { this.role = role; return this; }
        public Builder isActive(boolean isActive)    { this.isActive = isActive; return this; }
        public Builder createdAt(LocalDateTime dt)   { this.createdAt = dt; return this; }

        public User build() {
            if (name == null || name.isBlank())
                throw new IllegalStateException("User name is required");
            if (email == null || email.isBlank())
                throw new IllegalStateException("User email is required");
            if (passwordHash == null || passwordHash.isBlank())
                throw new IllegalStateException("User passwordHash is required");
            return new User(this);
        }
    }
}
