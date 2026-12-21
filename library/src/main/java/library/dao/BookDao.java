package library.dao;

import library.model.Author;
import library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDao {

    private static final String SELECT =
            "SELECT b.id, b.title, b.year, b.price, a.id AS author_id, a.name AS author_name " +
            "FROM books b JOIN authors a ON a.id = b.author_id ";

    // CREATE
    public void add(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, year, price, author_id) VALUES (?, ?, ?, ?)";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setInt(2, book.getYear());
            ps.setBigDecimal(3, book.getPrice());
            ps.setInt(4, book.getAuthor().getId());
            ps.executeUpdate();
        }
    }

    // READ
    public List<Book> findAll() throws SQLException {
        return query(SELECT + "ORDER BY b.id", null);
    }

    // SEARCH (JOIN books + authors)
    public List<Book> searchByTitle(String text) throws SQLException {
        return query(SELECT + "WHERE LOWER(b.title) LIKE ? ORDER BY b.title",
                "%" + text.toLowerCase() + "%");
    }

    // UPDATE
    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, year = ?, price = ?, author_id = ? WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setInt(2, book.getYear());
            ps.setBigDecimal(3, book.getPrice());
            ps.setInt(4, book.getAuthor().getId());
            ps.setInt(5, book.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Book> query(String sql, String param) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(map(rs));
                }
            }
        }
        return books;
    }

    // Turn ResultSet into an object right away; never expose it
    private Book map(ResultSet rs) throws SQLException {
        Author author = new Author(rs.getInt("author_id"), rs.getString("author_name"));
        return new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("year"), rs.getBigDecimal("price"), author);
    }
}
