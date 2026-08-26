-- PostgreSQL seed data for menu service
-- Insert order matters because combo_details references foods and combos.

INSERT INTO categories (id, name, status, created_at, updated_at)
VALUES
    (1, 'Pizza', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 'Burger', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 'Drinks', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO foods (id, price, name, url, category_id, status, created_at, updated_at)
VALUES
    (1, 120000.00, 'Margherita Pizza', 'https://example.com/pizza.jpg', 1, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 90000.00, 'Beef Burger', 'https://example.com/burger.jpg', 2, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 25000.00, 'Cola', 'https://example.com/cola.jpg', 3, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (4, 150000.00, 'Pepperoni Pizza', 'https://example.com/pepperoni.jpg', 1, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (5, 110000.00, 'Chicken Burger', 'https://example.com/chicken-burger.jpg', 2, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO combos (id, name, status, created_at, updated_at)
VALUES
    (1, 'Lunch Combo', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 'Family Combo', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 'Weekend Combo', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO combo_details (food_id, combo_id, created_at)
VALUES
    (1, 1, CURRENT_TIMESTAMP),
    (3, 1, CURRENT_TIMESTAMP),
    (2, 2, CURRENT_TIMESTAMP),
    (4, 2, CURRENT_TIMESTAMP),
    (1, 3, CURRENT_TIMESTAMP),
    (2, 3, CURRENT_TIMESTAMP),
    (3, 3, CURRENT_TIMESTAMP),
    (5, 3, CURRENT_TIMESTAMP);

SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT COALESCE(MAX(id), 1) FROM categories));
SELECT setval(pg_get_serial_sequence('foods', 'id'), (SELECT COALESCE(MAX(id), 1) FROM foods));
SELECT setval(pg_get_serial_sequence('combos', 'id'), (SELECT COALESCE(MAX(id), 1) FROM combos));
