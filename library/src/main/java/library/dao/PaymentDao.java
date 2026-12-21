package library.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDao {

    // Transaction: save the payment AND mark the order PAID, or do neither
    public void pay(int orderId, BigDecimal amount, String last4) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE orders SET status = 'PAID' WHERE id = ? AND status = 'NEW'")) {
                    ps.setInt(1, orderId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalArgumentException("Order is already paid or does not exist");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO payments (order_id, amount, card_last4) VALUES (?, ?, ?)")) {
                    ps.setInt(1, orderId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, last4);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
