package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoanDao {

    // Issue a book to a reader
    public void issue(int bookId, int readerId) throws SQLException {
        String sql = "INSERT INTO loans (book_id, reader_id) VALUES (?, ?)";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setInt(2, readerId);
            ps.executeUpdate();
        }
    }

    // REPORT: JOIN + aggregate (COUNT + GROUP BY)
    public List<String> readerReport() throws SQLException {
        List<String> lines = new ArrayList<>();
        String sql = "SELECT r.name, COUNT(l.id) AS total " +
                     "FROM readers r LEFT JOIN loans l ON l.reader_id = r.id " +
                     "GROUP BY r.id, r.name " +
                     "ORDER BY total DESC, r.name";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add(rs.getString("name") + " - books borrowed: " + rs.getInt("total"));
            }
        }
        return lines;
    }
}
