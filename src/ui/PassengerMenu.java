package ui;

import service.BookingService;
import service.FlightService;
import java.util.Scanner;

public class PassengerMenu {
    public static void show(String userName,String userEmail, BookingService bookingService, FlightService flightService) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\nWelcome Passenger: " + userName);
            System.out.println("1. View Flights");
            System.out.println("2. Search Flights (by city)");
            System.out.println("3. Book Flight");
            System.out.println("4. View My Bookings");
            System.out.println("5. Cancel Booking");
            System.out.println("6. Exit");
            System.out.print("Choice: ");
            String ch =sc.nextLine();
            try {
                if (ch.equals("1")) {
                    flightService.printForward();
                }
                else if (ch.equals("2")) {
                System.out.print("Enter destination city: ");
                String city = sc.nextLine().trim();
                flightService.loadUpcomingToList(); // load all upcoming flights
                flightService.printByDestination(city);// print only matching flights
                    if(flightService.isFlight()==true){
                    bookingService.bookFlightbySearch(userEmail);}
            }
            else if (ch.equals("3")) {
                    bookingService.bookFlight(userEmail);
                } else if (ch.equals("4")) {
                    // list bookings
                    java.sql.Connection conn = dao.DBConnection.getConnection();
                    java.sql.PreparedStatement ps = conn.prepareStatement("SELECT b.booking_id, f.from_city, f.to_city, f.takeoff_time, b.seat_number, b.status FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.user_email = ?");
                    ps.setString(1, userEmail);
                    java.sql.ResultSet rs = ps.executeQuery();
                    boolean any=false;
                    while (rs.next()) {
                        any=true;
                        System.out.println("BookingID:" + rs.getInt("booking_id") + " " + rs.getString("from_city") + "->" + rs.getString("to_city") + " at " + rs.getTimestamp("takeoff_time") + " seat:" + rs.getString("seat_number") + " status:" + rs.getString("status"));
                    }
                    if (!any) System.out.println("No bookings found");
                    conn.close();
                } else if (ch.equals("5")) {
                    bookingService.cancelBookingWithRefund(userEmail);
                }else if (ch.equals("6")) {
                   break;
                } else{
                    System.out.println("❌ Invalid choice, try again.");
                }

            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
