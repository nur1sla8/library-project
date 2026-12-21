DROP TABLE IF EXISTS payments, order_items, orders, loans, books, readers, authors CASCADE;

CREATE TABLE authors (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE books (
    id        SERIAL PRIMARY KEY,
    title     VARCHAR(200) NOT NULL,
    year      INT CHECK (year BETWEEN 1 AND 2026),
    price     NUMERIC(8,2) NOT NULL DEFAULT 0 CHECK (price >= 0),
    author_id INT NOT NULL REFERENCES authors(id)
);

CREATE TABLE readers (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age  INT CHECK (age BETWEEN 7 AND 100)
);

CREATE TABLE loans (
    id        SERIAL PRIMARY KEY,
    book_id   INT NOT NULL REFERENCES books(id)   ON DELETE CASCADE,
    reader_id INT NOT NULL REFERENCES readers(id) ON DELETE CASCADE,
    loan_date DATE NOT NULL DEFAULT CURRENT_DATE
);

-- purchases: an order belongs to a reader and contains books
CREATE TABLE orders (
    id         SERIAL PRIMARY KEY,
    reader_id  INT NOT NULL REFERENCES readers(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status     VARCHAR(10) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'PAID'))
);

-- price is copied from books at order time, so later price changes do not affect old orders
CREATE TABLE order_items (
    id       SERIAL PRIMARY KEY,
    order_id INT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    book_id  INT NOT NULL REFERENCES books(id),
    price    NUMERIC(8,2) NOT NULL
);

-- demo payment: only the last 4 digits of the card are stored
CREATE TABLE payments (
    id         SERIAL PRIMARY KEY,
    order_id   INT NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
    amount     NUMERIC(10,2) NOT NULL,
    card_last4 CHAR(4) NOT NULL,
    paid_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- sample data for the demo
INSERT INTO authors (name) VALUES ('Tolstoy'), ('Orwell');
INSERT INTO books (title, year, price, author_id) VALUES
    ('War and Peace', 1869, 12.50, 1),
    ('Anna Karenina', 1877, 10.00, 1),
    ('1984', 1949, 8.00, 2);
INSERT INTO readers (name, age) VALUES ('Alina', 19), ('Bakyt', 21);
