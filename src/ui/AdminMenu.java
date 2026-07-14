package ui;

import dao.*;
import model.Flight;
import service.*;

import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.Scanner;

public class AdminMenu {
    public static void show(String adminEmail) {
        Scanner sc = new Scanner(System.in);
        FlightDAO flightDAO = new FlightDAO();
        FlightService flightService = new FlightService();

        while (true) {
            System.out.println("\n=== ADMIN PANEL ===");
            System.out.println("1. View All Flights");
            System.out.println("2. View All Bookings");
            System.out.println("3. Add Extra Flight");
            System.out.println("4. Schedule Flights for 7 days (auto)");
            System.out.println("5. Generate Passenger Report");
            System.out.println("6. Exit");

            System.out.print("Choice: ");
           String ch=sc.nextLine();
            try {
                if (ch.equals("1")) {
                    Connection conn = DBConnection.getConnection();
                    java.sql.Statement st = conn.createStatement();
                    java.sql.ResultSet rs = st.executeQuery("SELECT * FROM flights ORDER BY takeoff_time ASC");
                    while (rs.next()) {
                        System.out.println("Flight " + rs.getInt("flight_id") + " | "
                                + rs.getString("flight_name") + " | "
                                + rs.getString("from_city") + " → "
                                + rs.getString("to_city") + " | "
                                + rs.getTimestamp("takeoff_time") + " → "
                                + rs.getTimestamp("landing_time"));
                    }
                    conn.close();
                }
                else if (ch.equals("2")) {
                    Connection conn = DBConnection.getConnection();
                    java.sql.Statement st = conn.createStatement();
                    java.sql.ResultSet rs = st.executeQuery("SELECT * FROM bookings ORDER BY booking_time DESC");
                    System.out.println("All bookings:");
                    while (rs.next()) {
                        System.out.println("Booking: " + rs.getInt("booking_id")
                                + " | user:" + rs.getString("user_email")
                                + " | flight:" + rs.getInt("flight_id")
                                + " | seat:" + rs.getString("seat_number")
                                + " | status:" + rs.getString("status"));
                    }
                    conn.close();
                }
                else if (ch.equals("3")) {
                    try {
                        System.out.print("Flight name: ");
                        String name = sc.nextLine();
                        System.out.print("From city: ");
                        String from = sc.nextLine();
                        System.out.print("To city: ");
                        String to = sc.nextLine();

                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                        LocalDateTime takeoff;
                        while (true) {
                            System.out.print("Takeoff (yyyy-MM-ddTHH:mm): ");
                            String t1 = sc.nextLine();
                            try {
                                takeoff = LocalDateTime.parse(t1, formatter);
                                if (takeoff.isBefore(LocalDateTime.now())) {
                                    System.out.println("❌ Takeoff time must be in the future (from year 2025 onwards).");
                                    continue;
                                }
                                break; // ✅ valid future takeoff
                            } catch (Exception ex) {
                                System.out.println("❌ Invalid takeoff format! Example: 2025-08-19T13:00");
                            }
                        }

                        LocalDateTime landing;
                        while (true) {
                            System.out.print("Landing (yyyy-MM-ddTHH:mm): ");
                            String t2 = sc.nextLine();
                            try {
                                landing = LocalDateTime.parse(t2, formatter);
                                if (landing.isBefore(takeoff)) {
                                    System.out.println("❌ Landing must be after takeoff!");
                                    continue;
                                }
                                break; // ✅ valid landing
                            } catch (Exception ex) {
                                System.out.println("❌ Invalid landing format! Example: 2025-08-20T03:00");
                            }
                        }


                        System.out.print("Price: ");
                        double price = Double.parseDouble(sc.nextLine());
                        System.out.print("Max seats: ");
                        int seats = Integer.parseInt(sc.nextLine());
                        System.out.print("Gateway no: ");
                        int gw = Integer.parseInt(sc.nextLine());

                        Flight f = new Flight();
                        f.setFlightName(name);
                        f.setFromCity(from);
                        f.setToCity(to);
                        f.setTakeoffTime(takeoff);
                        f.setLandingTime(landing);
                        f.setPrice(price);
                        f.setMaxSeats(seats);
                        f.setGatewayNo(gw);

                        int fid = flightDAO.addFlightReturnId(f);
                        if (fid > 0) {
                            System.out.println("✅ Flight added successfully! ID = " + fid);
                            new SeatDAO().generateSeatsForFlight(fid, 10, 6);
                        } else {
                            System.out.println("❌ Failed to add flight");
                        }
                    } catch (Exception e) {
                        System.out.println("⚠️ Error adding flight. Please check your inputs.");
                    }
                }
                else if (ch.equals("4")) {   // ✅ FIXED — Auto scheduling works now
                    try {
                        Connection conn = DBConnection.getConnection();
                        FlightSchedulerUtil.generateFlightsForWeek(conn);
                        System.out.println("✅ Auto-scheduled flights for the next 7 days.");
                    } catch (Exception e) {
                        System.out.println("⚠️ Error in auto scheduling: " + e.getMessage());
                    }
                }
                else if(ch.equals("5")) {
                    new service.ReportService().generatePassengerReport();
                }
                else if (ch.equals("6")) {   // ✅ FIXED — Exit option
                    System.out.println("Exiting Admin Panel...");
                    break;
                }
                else {
                    System.out.println("❌ Invalid choice, try again.");
                }
            } catch (Exception e) {
                System.out.println("⚠️ " + e.getMessage());
            }
        }
    }
}
