package service;

import java.io.FileWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ReportService {

    private static final String REPORT_FILE = "all_passengers_report.txt";

    // Only admin can call this
    public static void generatePassengerReport() {
        try (Connection conn = dao.DBConnection.getConnection()) {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT u.email, u.name, u.phone, b.booking_id, b.seat_number, b.status, " +
                            "f.flight_name, f.from_city, f.to_city, f.takeoff_time, f.landing_time, f.price " +
                            "FROM users u " +
                            "JOIN bookings b ON u.email = b.user_email " +
                            "JOIN flights f ON b.flight_id = f.flight_id " +
                            "ORDER BY b.booking_id ASC"
            );

            // Open FileWriter in append mode (true)
            FileWriter fw = new FileWriter(REPORT_FILE, true);

            fw.write("\n=== Passenger Report Generated at " +
                    java.time.LocalDateTime.now() + " ===\n\n");

            while (rs.next()) {
                fw.write("User Email: " + rs.getString("email") + "\n");
                fw.write("Name: " + rs.getString("name") + "\n");
                fw.write("Phone: " + rs.getString("phone") + "\n");
                fw.write("Booking ID: " + rs.getInt("booking_id") + "\n");
                fw.write("Seat: " + rs.getString("seat_number") + "\n");
                fw.write("Status: " + rs.getString("status") + "\n");
                fw.write("Flight: " + rs.getString("flight_name") + " | " +
                        rs.getString("from_city") + " → " + rs.getString("to_city") + "\n");
                fw.write("Takeoff: " + rs.getTimestamp("takeoff_time") + "\n");
                fw.write("Landing: " + rs.getTimestamp("landing_time") + "\n");
                fw.write("Price: ₹" + rs.getDouble("price") + "\n");
                fw.write("-------------------------------\n");
            }

            fw.close();
            System.out.println("✅ Passenger report updated in: " + REPORT_FILE);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
