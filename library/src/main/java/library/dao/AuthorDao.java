package library.dao;

import library.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthorDao {

    // Finds the author by name or creates a new one. Always sets author.id
    public void findOrCreate(Author author) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM authors WHERE name = ?")) {
                ps.setString(1, author.getName());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        author.setId(rs.getInt("id"));
                        return;
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO authors (name) VALUES (?) RETURNING id")) {
                ps.setString(1, author.getName());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    author.setId(rs.getInt("id"));
                }
            }
        }
    }
}
