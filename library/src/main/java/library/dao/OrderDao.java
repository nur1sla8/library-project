package library.dao;

import library.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    private static final String SELECT =
            "SELECT o.id, r.name AS reader, o.created_at, o.status, " +
            "       COALESCE(SUM(i.price), 0) AS total, " +
            "       STRING_AGG(b.title, ', ' ORDER BY b.title) AS titles " +
            "FROM orders o " +
            "JOIN readers r ON r.id = o.reader_id " +
            "LEFT JOIN order_items i ON i.order_id = o.id " +
            "LEFT JOIN books b ON b.id = i.book_id ";
    private static final String GROUP = "GROUP BY o.id, r.name ";

    // Create an order with its items in ONE transaction: all or nothing
    public int create(int readerId, List<Integer> bookIds) throws SQLException {
        if (bookIds.isEmpty()) {
            throw new IllegalArgumentException("Choose at least one book");
        }
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (reader_id) VALUES (?) RETURNING id")) {
                    ps.setInt(1, readerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        orderId = rs.getInt(1);
                    }
                }
                // the price is copied from books at this moment
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO order_items (order_id, book_id, price) " +
                        "SELECT ?, id, price FROM books WHERE id = ?")) {
                    for (int bookId : bookIds) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, bookId);
                        if (ps.executeUpdate() == 0) {
                            throw new IllegalArgumentException("Book " + bookId + " not found");
                        }
                    }
                }
                c.commit();
                return orderId;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Order> findAll() throws SQLException {
        return query(SELECT + GROUP + "ORDER BY o.id DESC", null);
    }

    public Order findById(int id) throws SQLException {
        List<Order> list = query(SELECT + "WHERE o.id = ? " + GROUP, id);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Order> query(String sql, Integer param) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(new Order(rs.getInt("id"), rs.getString("reader"),
                            rs.getTimestamp("created_at").toString().substring(0, 16),
                            rs.getString("status"), rs.getBigDecimal("total"),
                            rs.getString("titles") == null ? "" : rs.getString("titles")));
                }
            }
        }
        return orders;
    }
}
