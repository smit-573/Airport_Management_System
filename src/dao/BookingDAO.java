package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    public List<Integer> getActiveBookingIds(String userEmail) throws SQLException {
        List<Integer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT booking_id FROM bookings WHERE user_email = ? AND status = 'CONFIRMED'")) {
            ps.setString(1, userEmail);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getInt("booking_id"));
        }
        return list;
    }

    public int insertBookingReturnId(String userEmail, int flightId, String seatNo) throws SQLException {
        String sql = "INSERT INTO bookings (user_email, flight_id, seat_number, status) VALUES (?, ?, ?, 'CONFIRMED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, userEmail);
            ps.setInt(2, flightId);
            ps.setString(3, seatNo);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    public boolean cancelBooking(int bookingId, String userEmail) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ? AND user_email = ?")) {
            ps.setInt(1, bookingId);
            ps.setString(2, userEmail);
            return ps.executeUpdate() > 0;
        }
    }

    public BookingInfo getBookingInfo(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT b.booking_id, b.user_email, b.flight_id, b.seat_number, b.booking_time, b.status, f.from_city, f.to_city, f.takeoff_time " +
                             "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.booking_id = ?")) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                BookingInfo info = new BookingInfo();
                info.bookingId = rs.getInt("booking_id");
                info.userEmail = rs.getString("user_email");
                info.flightId = rs.getInt("flight_id");
                info.seatNumber = rs.getString("seat_number");
                info.bookingTime = rs.getTimestamp("booking_time");
                info.status = rs.getString("status");
                info.fromCity = rs.getString("from_city");
                info.toCity = rs.getString("to_city");
                info.takeoffTime = rs.getTimestamp("takeoff_time");
                return info;
            }
        }
        return null;
    }

    public static class BookingInfo {
        public int bookingId;
        public String userEmail;
        public int flightId;
        public String seatNumber;
        public Timestamp bookingTime;
        public String status;
        public String fromCity, toCity;
        public Timestamp takeoffTime;
    }
}
