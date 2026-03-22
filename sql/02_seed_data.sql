-- =============================================================
--  SEED DATA
--  File : sql/02_seed_data.sql
--  Run this AFTER 01_schema.sql
--
--  HOW TO RUN:
--  mysql -u root -p online_shopping_db < sql/02_seed_data.sql
-- =============================================================

USE online_shopping_db;

-- -------------------------------------------------------------
--  Categories
-- -------------------------------------------------------------
INSERT INTO categories (name, description) VALUES
('Electronics',   'Mobile phones, laptops, accessories'),
('Clothing',      'Men and women apparel'),
('Books',         'Fiction, non-fiction, technical'),
('Home & Kitchen','Appliances and cookware'),
('Sports',        'Fitness equipment and sportswear');

-- -------------------------------------------------------------
--  Products
-- -------------------------------------------------------------
INSERT INTO products (category_id, name, description, price, stock_qty) VALUES
(1, 'Samsung Galaxy S24',   '6.2 inch AMOLED, 256GB',           79999.00, 50),
(1, 'Apple MacBook Air M2', '13 inch, 8GB RAM, 256GB SSD',      99999.00, 30),
(1, 'Sony WH-1000XM5',      'Noise cancelling wireless headset', 24999.00, 100),
(2, 'Levi\'s 501 Jeans',    'Classic straight fit, blue',         3999.00, 200),
(2, 'Nike Dri-FIT T-Shirt', 'Breathable training shirt',          1999.00, 300),
(3, 'Clean Code',           'Robert C. Martin - Programming',      599.00, 150),
(3, 'Atomic Habits',        'James Clear - Self improvement',      449.00, 200),
(4, 'Instant Pot Duo 7-in-1','Electric pressure cooker 6Qt',      7999.00, 75),
(5, 'Yoga Mat Premium',     'Non-slip 6mm thick mat',             1299.00, 120);
