package library.model;

import java.math.BigDecimal;

public class Book {
    private int id;
    private String title;
    private int year;
    private BigDecimal price;
    private Author author;   // composition: a book has an author

    public Book(String title, int year, BigDecimal price, Author author) {
        this(0, title, year, price, author);
    }

    public Book(int id, String title, int year, BigDecimal price, Author author) {
        this.id = id;
        setTitle(title);
        setYear(year);
        setPrice(price);
        setAuthor(author);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public BigDecimal getPrice() { return price; }
    public Author getAuthor() { return author; }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        this.title = title.trim();
    }

    public void setYear(int year) {
        if (year < 1 || year > 2026) {
            throw new IllegalArgumentException("Year must be between 1 and 2026");
        }
        this.year = year;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Price must be 0 or more");
        }
        this.price = price;
    }

    public void setAuthor(Author author) {
        if (author == null) {
            throw new IllegalArgumentException("Book must have an author");
        }
        this.author = author;
    }

    @Override
    public String toString() {
        return id + ". " + title + " by " + author + " (" + year + "), $" + price.toPlainString();
    }
}
