CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    product VARCHAR(100) NOT NULL,
    total_price NUMERIC(10, 2) NOT NULL CHECK (total_price >= 0)
);

INSERT INTO orders (customer_name, product, total_price) VALUES
    ('Tomiris', 'Laptop', 1500.00),
    ('Aigerim', 'Headphones', 80.50);