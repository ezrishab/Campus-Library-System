-- Library Management System — PostgreSQL schema
CREATE TABLE members (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) UNIQUE NOT NULL,
    joined_on   DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE books (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    author      VARCHAR(100) NOT NULL,
    isbn        VARCHAR(20) UNIQUE,
    total_copies INT NOT NULL DEFAULT 1 CHECK (total_copies >= 0)
);

CREATE TABLE issues (
    id          SERIAL PRIMARY KEY,
    book_id     INT NOT NULL REFERENCES books(id),
    member_id   INT NOT NULL REFERENCES members(id),
    issued_on   DATE NOT NULL DEFAULT CURRENT_DATE,
    returned_on DATE,
    fine        INT NOT NULL DEFAULT 0 CHECK (fine >= 0),
    CHECK (returned_on IS NULL OR returned_on >= issued_on)
);

INSERT INTO members (name, email) VALUES ('Rishab Kumar', 'rishab@example.com');
INSERT INTO books (title, author, total_copies) VALUES
    ('Java: The Complete Reference', 'Herbert Schildt', 3),
    ('Database System Concepts', 'Silberschatz', 2),
    ('Operating System Concepts', 'Silberschatz', 2);

-- Books currently issued
SELECT b.title, m.name, i.issued_on
FROM issues i
JOIN books b ON b.id = i.book_id
JOIN members m ON m.id = i.member_id
WHERE i.returned_on IS NULL;
