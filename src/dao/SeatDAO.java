package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {
    public List<String> getAvailableSeats(int flightId) throws SQLException {
        List<String> seats = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT seat_no FROM seats WHERE flight_id = ? AND is_booked = FALSE")) {
            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) seats.add(rs.getString("seat_no"));
        }
        return seats;
    }

    public boolean reserveSeat(int flightId, String seatNo, String userEmail) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement check = conn.prepareStatement("SELECT is_booked FROM seats WHERE flight_id = ? AND seat_no = ?")) {
            check.setInt(1, flightId);
            check.setString(2, seatNo);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) return false;
            if (rs.getBoolean("is_booked")) return false;

            PreparedStatement upd = conn.prepareStatement("UPDATE seats SET is_booked = TRUE, booked_by = ? WHERE flight_id = ? AND seat_no = ?");
            upd.setString(1, userEmail);
            upd.setInt(2, flightId);
            upd.setString(3, seatNo);
            return upd.executeUpdate() > 0;
        }
    }

    public boolean releaseSeat(int flightId, String seatNo) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement upd = conn.prepareStatement("UPDATE seats SET is_booked = FALSE, booked_by = NULL WHERE flight_id = ? AND seat_no = ?")) {
            upd.setInt(1, flightId);
            upd.setString(2, seatNo);
            return upd.executeUpdate() > 0;
        }
    }

    public void generateSeatsForFlight(int flightId, int rows, int cols) throws SQLException {
        // Example: rows=10, cols=6 (A-F seats per row)
        String[] seatTypes = {"Window", "Middle", "Aisle", "Aisle", "Middle", "Window"};

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO seats (flight_id, seat_no, seat_type, is_booked) VALUES (?, ?, ?, FALSE)"
            );

            for (int r = 1; r <= rows; r++) {
                for (int c = 0; c < cols; c++) {
                    String seatNo = "" + (char)('A' + c) + r;  // A1, B1, ...
                    String seatType = seatTypes[c];            // Window/Middle/Aisle

                    ps.setInt(1, flightId);
                    ps.setString(2, seatNo);
                    ps.setString(3, seatType);
                    ps.addBatch();
                }
            }

            ps.executeBatch();
            conn.commit();
        }
    }
    public void displaySeatLayout(int flightId) throws SQLException {
        List<String> seats = new ArrayList<>();
        List<String> types = new ArrayList<>();
        List<Boolean> booked = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT seat_no, seat_type, is_booked FROM seats WHERE flight_id = ?")) {
            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                seats.add(rs.getString("seat_no"));       // A1, B1...
                types.add(rs.getString("seat_type"));     // W/M/A
                booked.add(rs.getBoolean("is_booked"));   // true/false
            }
        }

        // find max row number
        int maxRow = 0;
        for (String s : seats) {
            int num = Integer.parseInt(s.replaceAll("[^0-9]", ""));
            if (num > maxRow) maxRow = num;
        }

        String[] cols = {"A", "B", "C", "D", "E", "F"};

        System.out.println("\nCabin ^");
        System.out.println("Window  Middel  Aisle   Aisle  Middle  Window");
        for (int row = 1; row <= maxRow; row++) {
            for (String col : cols) {
                String code = col + row; // A1, B1 ...
                int index = seats.indexOf(code);
                if (index != -1) {
                    String seat = booked.get(index) ? code + "(X)" : code + "(" + types.get(index).charAt(0) + ")";
                    System.out.print(seat + "\t");
                } else {
                    System.out.print("\t");
                }
            }
            System.out.println();
        }
    }



}
