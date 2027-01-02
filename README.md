# Campus Library System

A Java library management system for BCA/BTech DBMS and Java projects — manage books and members, issue and return books, reserve issued books in a first-in first-out queue, and calculate late fines. Includes a PostgreSQL database schema.

By **Rishab Kumar** (ezrishab) — final-year BCA student, CIMAGE Professional College, Patna.

## Features
- Add, search and list books
- Search books by author name
- List overdue books and count available books
- See which books a member currently holds and each issued book's due date (issue date + 14 days)
- Register library members
- Issue a book to a member (with availability check)
- Reserve an issued book: members join a FIFO reservation queue, duplicate reservations are rejected, and after return the book is held for the first member in the queue
- Return a book with automatic late-fine calculation (₹5/day after 14 days)
- Renew an issued book for another 14 days when nobody has reserved it, and check the fine due so far before returning
- See a member's total fine due across all their overdue books in one call
- Member borrow limit: each member can hold at most 3 books at a time; `canBorrow` and `remainingBorrowLimit` check the limit before issuing
- Cancel a reservation with `cancelReservation` — the rest of the FIFO queue keeps its order and the next member moves to the front
- PostgreSQL schema with primary/foreign keys and constraints
- Plain-Java tests for issue/return rules, reservation queue order, fine boundary and overdue checks (`src/LibraryTest.java`)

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

## Author

**Rishab Kumar** (ezrishab) — Final-Year BCA student at CIMAGE Professional College, Patna, India (2024–2027), building with Flutter, Java, React and Python. Open to internships and entry-level IT roles.

- GitHub: https://github.com/ezrishab
- LinkedIn: https://www.linkedin.com/in/ezrishab/
- Instagram: https://www.instagram.com/ezrishab/
- Portfolio: https://ezrishab.github.io/
- Google Developer: https://g.dev/ezrishab
