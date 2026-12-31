# Campus Library System

A Java library management system for BCA/BTech DBMS and Java projects — manage books and members, issue and return books, and calculate late fines. Includes a PostgreSQL database schema.

By **Rishab Kumar** — final-year BCA student, CIMAGE Professional College, Patna.

## Features
- Add, search and list books
- Search books by author name
- List overdue books and count available books
- Register library members
- Issue a book to a member (with availability check)
- Return a book with automatic late-fine calculation (₹5/day after 14 days)
- PostgreSQL schema with primary/foreign keys and constraints
- Plain-Java tests for issue/return rules, fine boundary and overdue checks (`src/LibraryTest.java`)

## Tech stack
- Java (OOP: classes, encapsulation, collections)
- PostgreSQL (schema in `sql/schema.sql`)

## Run the demo (no database needed)
```bash
cd src
javac Main.java Library.java Book.java Member.java
java -ea Main
```

## Run the tests (no database needed)
```bash
cd src
javac Library.java Book.java Member.java LibraryTest.java
java -ea LibraryTest
```

## Database setup
```bash
psql -U postgres -d library_db -f sql/schema.sql
```

## Project structure
```
src/   Java source (Book, Member, Library, Main, LibraryTest)
sql/   PostgreSQL schema + sample data
```

## Future scope
- JDBC connection to PostgreSQL
- Login for librarian/member roles
- Book reservation queue

## Author

**Rishab Kumar** — final-year BCA student, CIMAGE Professional College, Patna (2024–2027). Open to internships and entry-level IT roles.

- GitHub: https://github.com/ezrishab
- LinkedIn: https://www.linkedin.com/in/ezrishab/
