package library.dao;

import library.model.Reader;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReaderDao {

    // CREATE
    public void add(Reader reader) throws SQLException {
        String sql = "INSERT INTO readers (name, age) VALUES (?, ?)";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reader.getName());
            ps.setInt(2, reader.getAge());
            ps.executeUpdate();
        }
    }

    // READ
    public List<Reader> findAll() throws SQLException {
        List<Reader> readers = new ArrayList<>();
        String sql = "SELECT id, name, age FROM readers ORDER BY id";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                readers.add(new Reader(rs.getInt("id"), rs.getString("name"), rs.getInt("age")));
            }
        }
        return readers;
    }

    // UPDATE
    public boolean update(Reader reader) throws SQLException {
        String sql = "UPDATE readers SET name = ?, age = ? WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reader.getName());
            ps.setInt(2, reader.getAge());
            ps.setInt(3, reader.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM readers WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
