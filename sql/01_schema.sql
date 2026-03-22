-- =============================================================
--  ONLINE SHOPPING PLATFORM — DATABASE SCHEMA
--  File    : sql/01_schema.sql
--  Database: online_shopping_db
--  Engine  : MySQL 8.0
--
--  EXECUTION ORDER (run top to bottom):
--  1. Create database
--  2. users          (auth domain)
--  3. categories     (product domain)
--  4. products       (product domain)
--  5. carts          (cart domain)
--  6. cart_items     (cart domain)
--  7. orders         (order domain)
--  8. order_items    (order domain)
--  9. payments       (payment domain)
-- 10. shipments      (shipping domain)
-- 11. reviews        (review domain)
--
--  HOW TO RUN:
--  Option 1: IntelliJ Database panel → open this file → Run
--  Option 2: MySQL CLI:
--            mysql -u root -p < sql/01_schema.sql
-- =============================================================

-- -------------------------------------------------------------
--  Create and select the database
-- -------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS online_shopping_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE online_shopping_db;

-- -------------------------------------------------------------
--  Drop tables in reverse FK dependency order
--  (safe to re-run this script from scratch)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS shipments;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- =============================================================
--  TABLE 1: users
--  Domain  : com.cognizant.common.auth
--  Model   : User.java
--  Pattern : Repository (UserRepository / UserRepositoryImpl)
-- =============================================================
CREATE TABLE users (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100)    NOT NULL,
    email         VARCHAR(150)    NOT NULL UNIQUE,
    password_hash VARCHAR(255)    NOT NULL,    -- SHA-256 hash, never plain text
    role          ENUM('ADMIN','USER','MANAGER') NOT NULL DEFAULT 'USER',
    is_active     BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
                                  ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 2: categories
--  Domain  : com.cognizant.product
--  Model   : Category.java
-- =============================================================
CREATE TABLE categories (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    description VARCHAR(500),
    is_active   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 3: products
--  Domain  : com.cognizant.product
--  Model   : Product.java  (Builder pattern)
--  Pattern : Repository (ProductRepository / ProductRepositoryImpl)
-- =============================================================
CREATE TABLE products (
    id            BIGINT           NOT NULL AUTO_INCREMENT,
    category_id   BIGINT           NOT NULL,
    name          VARCHAR(200)     NOT NULL,
    description   TEXT,
    price         DECIMAL(10, 2)   NOT NULL,
    stock_qty     INT              NOT NULL DEFAULT 0,
    image_url     VARCHAR(500),
    is_active     BOOLEAN          NOT NULL DEFAULT TRUE,
    created_at    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP
                                   ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_products_category (category_id),
    INDEX idx_products_name     (name),
    INDEX idx_products_price    (price)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 4: carts
--  Domain  : com.cognizant.cart
--  Model   : Cart.java  (Builder pattern)
--  Note    : One active cart per user at a time
-- =============================================================
CREATE TABLE carts (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL UNIQUE,              -- one cart per user
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
                           ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_carts_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 5: cart_items
--  Domain  : com.cognizant.cart
--  Model   : CartItem.java
-- =============================================================
CREATE TABLE cart_items (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    cart_id     BIGINT          NOT NULL,
    product_id  BIGINT          NOT NULL,
    quantity    INT             NOT NULL DEFAULT 1,
    unit_price  DECIMAL(10, 2)  NOT NULL,               -- price at time of adding
    PRIMARY KEY (id),
    CONSTRAINT fk_cart_items_cart
        FOREIGN KEY (cart_id) REFERENCES carts(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cart_items_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    UNIQUE KEY uq_cart_product (cart_id, product_id),   -- one entry per product per cart
    INDEX idx_cart_items_cart    (cart_id),
    INDEX idx_cart_items_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 6: orders
--  Domain  : com.cognizant.order
--  Model   : Order.java  (Builder pattern)
--  Pattern : Repository (OrderRepository / OrderRepositoryImpl)
--  Events  : OrderServiceImpl fires ORDER_PLACED on EventBus
-- =============================================================
CREATE TABLE orders (
    id               BIGINT           NOT NULL AUTO_INCREMENT,
    user_id          BIGINT           NOT NULL,
    status           ENUM(
                        'PENDING',
                        'CONFIRMED',
                        'SHIPPED',
                        'DELIVERED',
                        'CANCELLED'
                     )                NOT NULL DEFAULT 'PENDING',
    total_amount     DECIMAL(10, 2)   NOT NULL,
    shipping_address VARCHAR(500)     NOT NULL,
    created_at       DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_orders_user   (user_id),
    INDEX idx_orders_status (status),
    INDEX idx_orders_date   (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 7: order_items
--  Domain  : com.cognizant.order
--  Model   : OrderItem.java
--  Note    : Snapshot of product price at time of order
-- =============================================================
CREATE TABLE order_items (
    id           BIGINT           NOT NULL AUTO_INCREMENT,
    order_id     BIGINT           NOT NULL,
    product_id   BIGINT           NOT NULL,
    product_name VARCHAR(200)     NOT NULL,              -- snapshot at order time
    quantity     INT              NOT NULL,
    unit_price   DECIMAL(10, 2)   NOT NULL,              -- snapshot at order time
    total_price  DECIMAL(10, 2)   NOT NULL,              -- quantity * unit_price
    PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_order_items_order   (order_id),
    INDEX idx_order_items_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 8: payments
--  Domain  : com.cognizant.payment
--  Model   : Payment.java  (Builder pattern)
--  Pattern : Strategy (CreditCard, UPI, CashOnDelivery)
--  Events  : PaymentServiceImpl fires PAYMENT_DONE on EventBus
-- =============================================================
CREATE TABLE payments (
    id               BIGINT           NOT NULL AUTO_INCREMENT,
    order_id         BIGINT           NOT NULL UNIQUE,   -- one payment per order
    user_id          BIGINT           NOT NULL,
    amount           DECIMAL(10, 2)   NOT NULL,
    payment_method   ENUM(
                        'CREDIT_CARD',
                        'UPI',
                        'CASH_ON_DELIVERY'
                     )                NOT NULL,
    status           ENUM(
                        'PENDING',
                        'SUCCESS',
                        'FAILED',
                        'REFUNDED'
                     )                NOT NULL DEFAULT 'PENDING',
    transaction_ref  VARCHAR(100),                       -- external reference / UTR
    paid_at          DATETIME,                           -- null until payment succeeds
    created_at       DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_payments_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_payments_order  (order_id),
    INDEX idx_payments_user   (user_id),
    INDEX idx_payments_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 9: shipments
--  Domain  : com.cognizant.shipping
--  Model   : Shipment.java  (Builder pattern)
--  Events  : ShippingServiceImpl subscribes to ORDER_PLACED
--            Auto-creates a shipment row when order is placed
-- =============================================================
CREATE TABLE shipments (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    order_id         BIGINT       NOT NULL UNIQUE,        -- one shipment per order
    user_id          BIGINT       NOT NULL,
    status           ENUM(
                        'PROCESSING',
                        'DISPATCHED',
                        'IN_TRANSIT',
                        'OUT_FOR_DELIVERY',
                        'DELIVERED',
                        'RETURNED'
                     )            NOT NULL DEFAULT 'PROCESSING',
    tracking_number  VARCHAR(100),
    carrier          VARCHAR(100),
    shipping_address VARCHAR(500) NOT NULL,
    dispatched_at    DATETIME,
    delivered_at     DATETIME,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                  ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_shipments_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_shipments_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_shipments_order  (order_id),
    INDEX idx_shipments_user   (user_id),
    INDEX idx_shipments_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
--  TABLE 10: reviews
--  Domain  : com.cognizant.review
--  Model   : Review.java  (Builder pattern)
--  Rule    : ReviewServiceImpl validates order status = DELIVERED
--            before allowing a review to be submitted
-- =============================================================
CREATE TABLE reviews (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    product_id  BIGINT      NOT NULL,
    user_id     BIGINT      NOT NULL,
    order_id    BIGINT      NOT NULL,                    -- ties review to a real purchase
    rating      TINYINT     NOT NULL,                    -- 1 to 5
    comment     TEXT,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_reviews_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reviews_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reviews_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5),
    UNIQUE KEY uq_user_product_order (user_id, product_id, order_id), -- one review per purchase
    INDEX idx_reviews_product (product_id),
    INDEX idx_reviews_user    (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
