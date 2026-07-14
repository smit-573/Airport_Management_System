package dao;

import model.Flight;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {
    public List<Flight> getUpcomingFlights() throws SQLException {
        List<Flight> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM flights WHERE takeoff_time > NOW() ORDER BY takeoff_time")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Flight f = new Flight();
                f.setFlightId(rs.getInt("flight_id"));
                f.setFlightName(rs.getString("flight_name"));
                f.setFromCity(rs.getString("from_city"));
                f.setToCity(rs.getString("to_city"));
                f.setTakeoffTime(rs.getTimestamp("takeoff_time").toLocalDateTime());
                f.setLandingTime(rs.getTimestamp("landing_time").toLocalDateTime());
                f.setPrice(rs.getDouble("price"));
                f.setMaxSeats(rs.getInt("max_seats"));
                f.setBookedSeats(rs.getInt("booked_seats"));
                f.setGatewayNo(rs.getInt("gateway_no"));
                list.add(f);
            }
        }
        return list;
    }

    public Flight getFlightById(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM flights WHERE flight_id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Flight f = new Flight();
                f.setFlightId(rs.getInt("flight_id"));
                f.setFlightName(rs.getString("flight_name"));
                f.setFromCity(rs.getString("from_city"));
                f.setToCity(rs.getString("to_city"));
                f.setTakeoffTime(rs.getTimestamp("takeoff_time").toLocalDateTime());
                f.setLandingTime(rs.getTimestamp("landing_time").toLocalDateTime());
                f.setPrice(rs.getDouble("price"));
                f.setMaxSeats(rs.getInt("max_seats"));
                f.setBookedSeats(rs.getInt("booked_seats"));
                f.setGatewayNo(rs.getInt("gateway_no"));
                return f;
            }
        }
        return null;
    }

    public int addFlightReturnId(Flight f) throws SQLException {
        String sql = "INSERT INTO flights (flight_name, from_city, to_city, takeoff_time, landing_time, last_landing_time, price, max_seats, gateway_no) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getFlightName());
            ps.setString(2, f.getFromCity());
            ps.setString(3, f.getToCity());
            ps.setTimestamp(4, Timestamp.valueOf(f.getTakeoffTime()));
            ps.setTimestamp(5, Timestamp.valueOf(f.getLandingTime()));
            ps.setTimestamp(6, Timestamp.valueOf(f.getLandingTime()));
            ps.setDouble(7, f.getPrice());
            ps.setInt(8, f.getMaxSeats());
            ps.setInt(9, f.getGatewayNo());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }
}
