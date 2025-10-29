DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS order_rows CASCADE;

DROP SEQUENCE IF EXISTS sequence;
CREATE SEQUENCE sequence AS INTEGER START WITH 1;

CREATE TABLE orders
(
    id INT NOT NULL PRIMARY KEY DEFAULT nextval('sequence'),
    order_number VARCHAR(255) NOT NULL,
    book_id      VARCHAR(255),
    customer_id  VARCHAR(255)
);

CREATE TABLE order_rows
(
    id INT NOT NULL PRIMARY KEY DEFAULT nextval('sequence'),
    order_id  INT   NOT NULL,
    item_name VARCHAR(255),
    quantity  INT,
    price     DECIMAL(10, 2),
    CONSTRAINT fk_order
        FOREIGN KEY (order_id)
            REFERENCES orders (id)
            ON DELETE CASCADE
);

