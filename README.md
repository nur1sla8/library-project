[README.md](https://github.com/user-attachments/files/36692386/README.md)
# Library - OOP and Databases course project

Java 17 + PostgreSQL + JDBC (DAO). Two ways to use it: console menu and website.

## Features
- CRUD for books (with price) and readers, search by title (JOIN)
- Issue a book to a reader, report of books borrowed per reader
- Website: books, readers, orders; order books and pay for them (demo payment)
- Payment: Luhn card check, only last 4 digits saved, order + payment saved in ONE transaction

## Run
1. Create database `library_db` and run `sql/schema.sql`
2. Set your password in `src/main/java/library/dao/Db.java`
3. Console: run `library.Main`
4. Website: run `library.web.Web`, open http://localhost:8080
   (test card: 4242 4242 4242 4242)

## Structure
model/ (Author, Book, Reader, Order) | dao/ (Db, AuthorDao, BookDao, ReaderDao, LoanDao, OrderDao, PaymentDao)
service/PaymentService (payment rules) | web/Web (website) | Main (console menu)

## Tables (7)
authors, books(price), readers, loans, orders, order_items, payments
