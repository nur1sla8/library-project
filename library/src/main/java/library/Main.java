package library;

import library.dao.AuthorDao;
import library.dao.BookDao;
import library.dao.LoanDao;
import library.dao.ReaderDao;
import library.model.Author;
import library.model.Book;
import library.model.Reader;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final AuthorDao authorDao = new AuthorDao();
    private static final BookDao bookDao = new BookDao();
    private static final ReaderDao readerDao = new ReaderDao();
    private static final LoanDao loanDao = new LoanDao();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            String choice = ask("Choice");
            try {
                switch (choice) {
                    case "1" -> addBook();
                    case "2" -> printAll(bookDao.findAll());
                    case "3" -> printAll(bookDao.searchByTitle(ask("Part of title")));
                    case "4" -> updateBook();
                    case "5" -> deleteBook();
                    case "6" -> addReader();
                    case "7" -> printAll(readerDao.findAll());
                    case "8" -> updateReader();
                    case "9" -> deleteReader();
                    case "10" -> issueBook();
                    case "11" -> printAll(loanDao.readerReport());
                    case "0" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("No such option");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    // ---------- Books ----------

    private static void addBook() throws SQLException {
        String title = ask("Title");
        int year = askInt("Year");
        BigDecimal price = askPrice("Price");
        Author author = new Author(ask("Author"));
        Book book = new Book(title, year, price, author);   // validation happens here, before the DB
        authorDao.findOrCreate(author);
        bookDao.add(book);
        System.out.println("Book added");
    }

    private static void updateBook() throws SQLException {
        int id = askInt("Book ID");
        String title = ask("New title");
        int year = askInt("New year");
        BigDecimal price = askPrice("New price");
        Author author = new Author(ask("Author"));
        Book book = new Book(id, title, year, price, author);
        authorDao.findOrCreate(author);
        System.out.println(bookDao.update(book) ? "Book updated" : "Book not found");
    }

    private static void deleteBook() throws SQLException {
        int id = askInt("Book ID");
        System.out.println(bookDao.delete(id) ? "Book deleted" : "Book not found");
    }

    // ---------- Readers ----------

    private static void addReader() throws SQLException {
        String name = ask("Name");
        int age = askInt("Age");
        readerDao.add(new Reader(name, age));
        System.out.println("Reader added");
    }

    private static void updateReader() throws SQLException {
        int id = askInt("Reader ID");
        String name = ask("New name");
        int age = askInt("New age");
        System.out.println(readerDao.update(new Reader(id, name, age))
                ? "Reader updated" : "Reader not found");
    }

    private static void deleteReader() throws SQLException {
        int id = askInt("Reader ID");
        System.out.println(readerDao.delete(id) ? "Reader deleted" : "Reader not found");
    }

    // ---------- Loans ----------

    private static void issueBook() throws SQLException {
        int bookId = askInt("Book ID");
        int readerId = askInt("Reader ID");
        loanDao.issue(bookId, readerId);
        System.out.println("Book issued");
    }

    // ---------- Helpers ----------

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Library ===");
        System.out.println("1. Add book          6. Add reader");
        System.out.println("2. List books        7. List readers");
        System.out.println("3. Search book       8. Update reader");
        System.out.println("4. Update book       9. Delete reader");
        System.out.println("5. Delete book       10. Issue book to reader");
        System.out.println("11. Report: books borrowed per reader");
        System.out.println("0. Exit");
    }

    private static String ask(String text) {
        System.out.print(text + ": ");
        return in.nextLine().trim();
    }

    private static int askInt(String text) {
        try {
            return Integer.parseInt(ask(text));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("a number is required");
        }
    }

    private static BigDecimal askPrice(String text) {
        try {
            return new BigDecimal(ask(text).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("a price like 9.99 is required");
        }
    }

    private static void printAll(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("Nothing found");
        } else {
            items.forEach(System.out::println);
        }
    }
}
