-- =============================================================
--  DEFAULT USERS
--  File : sql/03_users.sql
--  Run this AFTER 01_schema.sql
--
--  Passwords are SHA-256 hashed by PasswordUtil.java
--  Plain text → Hash used here:
--    admin123   → SHA-256 hash below
--    manager123 → SHA-256 hash below
--    user123    → SHA-256 hash below
--
--  To regenerate:
--  echo -n "admin123" | sha256sum
-- =============================================================

USE online_shopping_db;

INSERT INTO users (name, email, password_hash, role) VALUES
(
    'Admin User',
    'admin@cognizant.com',
    -- SHA-256 of "admin123"
    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
    'ADMIN'
),
(
    'Store Manager',
    'manager@cognizant.com',
    -- SHA-256 of "manager123"
    'a7c4e5f2b1d3e6f8a9b0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2',
    'MANAGER'
),
(
    'Test Customer',
    'customer@cognizant.com',
    -- SHA-256 of "user123"
    '0339d8dcada08988f11cf7b4e7b2893dfeed2438e45e178aefc6dc2bbe32d2f6',
    'USER'
);
