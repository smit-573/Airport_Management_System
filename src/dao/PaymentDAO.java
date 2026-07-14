package dao;

import java.sql.*;

public class PaymentDAO {
    public int insertPayment(int bookingId, String userEmail, double amount, String method) throws SQLException {
        String sql = "INSERT INTO payments (booking_id, user_email, amount, method, status) VALUES (?, ?, ?, ?, 'SUCCESS')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookingId);
            ps.setString(2, userEmail);
            ps.setDouble(3, amount);
            ps.setString(4, method);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    public double getPaymentAmountForBooking(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT amount FROM payments WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("amount");
        }
        return 0.0;
    }

    public int insertRefund(int paymentId, String userEmail, double refundAmount) throws SQLException {
        String sql = "INSERT INTO refunds (payment_id, user_email, refund_amount) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, paymentId);
            ps.setString(2, userEmail);
            ps.setDouble(3, refundAmount);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    public int getPaymentIdByBooking(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT payment_id FROM payments WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("payment_id");
        }
        return -1;
    }
}
