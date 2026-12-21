package library.service;

import library.dao.OrderDao;
import library.dao.PaymentDao;
import library.model.Order;

import java.sql.SQLException;

// Business rules for payment (the "Service" layer). This is a DEMO payment:
// no real money moves, and the full card number is never saved.
public class PaymentService {
    private final OrderDao orderDao = new OrderDao();
    private final PaymentDao paymentDao = new PaymentDao();

    public void pay(int orderId, String cardNumber, String holder) throws SQLException {
        if (holder == null || holder.isBlank()) {
            throw new IllegalArgumentException("Card holder name must not be empty");
        }
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("[ -]", "");
        if (!digits.matches("\\d{16}") || !luhnValid(digits)) {
            throw new IllegalArgumentException("Card number is not valid");
        }
        Order order = orderDao.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        if (order.isPaid()) {
            throw new IllegalArgumentException("Order is already paid");
        }
        paymentDao.pay(orderId, order.getTotal(), digits.substring(12));
    }

    // Luhn check: standard checksum every real card number passes
    static boolean luhnValid(String digits) {
        int sum = 0;
        boolean second = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (second) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            second = !second;
        }
        return sum % 10 == 0;
    }
}
