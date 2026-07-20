-- ShopSphere Console E-Commerce Seed Data

USE shopsphere;

-- 1. Seed Initial Admin Account
-- Password is 'Admin@123'
INSERT INTO users (full_name, email, password_hash, phone, role)
VALUES ('System Administrator', 'admin@shopsphere.com', '$2a$10$1mI.XbjNcKl0TZ4YGXnmY.DuFcPjkT7Z5fk7V7.y.lDETcVtp1.yu', '+1234567890', 'ADMIN');

-- 2. Seed Sample Categories
INSERT INTO categories (name, description, active) VALUES
('Electronics', 'Smartphones, Laptops, Headphones, and other Gadgets', TRUE),
('Books', 'Educational, Fiction, Non-Fiction, and tech books', TRUE),
('Fashion', 'Clothing, footwear, and accessories', TRUE),
('Home & Kitchen', 'Home appliances, cookware, and dining accessories', TRUE);

-- 3. Seed Sample Products
-- Products for Electronics
INSERT INTO products (name, description, price, stock_quantity, category_id, active) VALUES
('Flagship Smartphone', 'High-end smartphone with 128GB storage and stellar camera', 799.99, 25, (SELECT id FROM categories WHERE name = 'Electronics'), TRUE),
('Pro Laptop', 'Ultra-thin developer laptop with 16GB RAM and 512GB SSD', 1299.50, 10, (SELECT id FROM categories WHERE name = 'Electronics'), TRUE),
('Wireless Headphones', 'Active noise cancelling over-ear headphones with 30hr battery', 199.99, 50, (SELECT id FROM categories WHERE name = 'Electronics'), TRUE),
('Smart Watch', 'Fitness tracker and smartwatch with heart rate monitoring', 149.00, 30, (SELECT id FROM categories WHERE name = 'Electronics'), TRUE);

-- Products for Books
INSERT INTO products (name, description, price, stock_quantity, category_id, active) VALUES
('Java Programming Guide', 'A comprehensive guide to learning Java from basic to advanced concepts', 45.00, 100, (SELECT id FROM categories WHERE name = 'Books'), TRUE),
('Designing Data-Intensive Apps', 'Understand the principles and systems underlying modern data architectures', 49.99, 40, (SELECT id FROM categories WHERE name = 'Books'), TRUE),
('Introduction to Algorithms', 'The classic textbook containing a thorough analysis of algorithms', 79.95, 15, (SELECT id FROM categories WHERE name = 'Books'), TRUE);

-- Products for Fashion
INSERT INTO products (name, description, price, stock_quantity, category_id, active) VALUES
('Premium Leather Jacket', '100% genuine black leather jacket with sleek modern fit', 180.00, 8, (SELECT id FROM categories WHERE name = 'Fashion'), TRUE),
('Running Shoes', 'Breathable athletic mesh shoes with high response cushioning', 89.99, 60, (SELECT id FROM categories WHERE name = 'Fashion'), TRUE),
('Classic Sunglasses', 'Polarized UV-protection retro style sunglasses', 24.50, 150, (SELECT id FROM categories WHERE name = 'Fashion'), TRUE);

-- Products for Home & Kitchen
INSERT INTO products (name, description, price, stock_quantity, category_id, active) VALUES
('Drip Coffee Maker', '12-cup programmable coffee maker with auto-shutoff', 39.99, 20, (SELECT id FROM categories WHERE name = 'Home & Kitchen'), TRUE),
('Stainless Steel Cookware Set', '10-piece professional tri-ply clad induction-ready cookware set', 249.99, 5, (SELECT id FROM categories WHERE name = 'Home & Kitchen'), TRUE),
('Air Fryer', 'Large 5.8-quart digital air fryer with 8 cooking presets', 99.50, 15, (SELECT id FROM categories WHERE name = 'Home & Kitchen'), TRUE);
