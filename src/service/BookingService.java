package service;

import dao.*;
import java.io.*;
import java.sql.*;
import java.util.*;

public class BookingService implements BookingServiceInterface{
    private BookingDAO bookingDAO = new BookingDAO();
    private PaymentDAO paymentDAO = new PaymentDAO();
    private SeatDAO seatDAO = new SeatDAO();
    private FlightDAO flightDAO = new FlightDAO();

    // book with payment and seat selection (minimal changes to existing flow). Uses transactions in DAOs
    public void bookFlight(String userEmail) {
        try (Connection conn = dao.DBConnection.getConnection()) {
            Scanner sc = new Scanner(System.in);
            FlightDAO fd = new FlightDAO();

            // === Flight Selection Loop ===
            System.out.println("Available flights:");
            for (model.Flight f : fd.getUpcomingFlights()) {
                System.out.println("ID:" + f.getFlightId() + " " + f.getFromCity() + "->" + f.getToCity()
                        + " at " + f.getTakeoffTime() + " Price: ₹" + f.getPrice());
            }
            model.Flight flight = null;
            while (flight == null) {
                System.out.print("Enter Flight ID to book: ");
                int flightId;
                try {
                    flightId = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid number. Try again.");
                    continue;
                }
                flight = fd.getFlightById(flightId);
                if (flight == null) {
                    System.out.println("❌ Invalid flight ID. Try again.");
                }
                else {
                    // check same-day booking
                    PreparedStatement checkStmt = conn.prepareStatement(
                            "SELECT b.booking_id FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                                    "WHERE b.user_email = ? AND DATE(f.takeoff_time) = DATE(?) AND b.status = 'CONFIRMED'");
                    checkStmt.setString(1, userEmail);
                    checkStmt.setTimestamp(2, Timestamp.valueOf(flight.getTakeoffTime()));
                    ResultSet rs = checkStmt.executeQuery();
                    if (rs.next()) {
                        System.out.println("❌ You already have a booking on this date. Choose another flight.");
                        flight = null; // reset to reselect
                    }
                }
            }

            // === Seat Selection Loop ===
            seatDAO.displaySeatLayout(flight.getFlightId());
            String seatChoice = null;
            while (seatChoice == null) {
                List<String> seats = seatDAO.getAvailableSeats(flight.getFlightId());
                if (seats.isEmpty()) {
                    System.out.println("No seats available for this flight.");
                    return;
                }

                System.out.print("Enter seat number to choose: ");
                String choice = sc.nextLine();
                if (seatDAO.reserveSeat(flight.getFlightId(), choice, userEmail)) {
                    seatChoice = choice; // success
                } else {
                    System.out.println("❌ Seat not available. Please choose another.");
                }
            }

            // === Payment Step ===
            String method;
            while (true){
            System.out.println("Ticket Price: ₹" + flight.getPrice());
            System.out.print("Enter Payment Method (UPI/Card): ");
             method = sc.nextLine();
            if(method.equalsIgnoreCase("upi") || method.equalsIgnoreCase("card")) {

                System.out.print("Confirm Payment (yes/no): ");
                String confirm = sc.nextLine();

                if (!confirm.equalsIgnoreCase("yes")) {
                    System.out.println("❌ Payment cancelled. Booking not completed.");
                    seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                    return; // exit method
                }
                break;
            }
            }

// === Booking & Payment Transaction ===
            try {
                conn.setAutoCommit(false);
                int bookingId = bookingDAO.insertBookingReturnId(userEmail, flight.getFlightId(), seatChoice);
                if (bookingId < 0) {
                    conn.rollback();
                    System.out.println("Booking failed");
                    seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                    return;
                }
                int paymentId = paymentDAO.insertPayment(bookingId, userEmail, flight.getPrice(), method);
                if (paymentId < 0) {
                    conn.rollback();
                    System.out.println("Payment failed");
                    seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                    return;
                }
                conn.commit();
                System.out.println("✅ Booking confirmed. Booking ID: " + bookingId);
                generateReceipt(userEmail, bookingId, flight, seatChoice, flight.getPrice(), method);
            } catch (Exception ex) {
                conn.rollback();
                seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void bookFlightbySearch(String userEmail) {
        try (Connection conn = dao.DBConnection.getConnection()) {
            Scanner sc = new Scanner(System.in);
            FlightDAO fd = new FlightDAO();
            model.Flight flight = null;
            while (flight == null) {
                System.out.print("Enter Flight ID to book: ");
                int flightId;
                try {
                    flightId = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid number. Try again.");
                    continue;
                }
                flight = fd.getFlightById(flightId);
                if (flight == null) {
                    System.out.println("❌ Invalid flight ID. Try again.");
                } else {
                    // check same-day booking
                    PreparedStatement checkStmt = conn.prepareStatement(
                            "SELECT b.booking_id FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                                    "WHERE b.user_email = ? AND DATE(f.takeoff_time) = DATE(?) AND b.status = 'CONFIRMED'");
                    checkStmt.setString(1, userEmail);
                    checkStmt.setTimestamp(2, Timestamp.valueOf(flight.getTakeoffTime()));
                    ResultSet rs = checkStmt.executeQuery();
                    if (rs.next()) {
                        System.out.println("❌ You already have a booking on this date. Choose another flight.");
                        flight = null; // reset to reselect
                    }
                }
            }

            // === Seat Selection Loop ===
            seatDAO.displaySeatLayout(flight.getFlightId());
            String seatChoice = null;
            while (seatChoice == null) {
                List<String> seats = seatDAO.getAvailableSeats(flight.getFlightId());
                if (seats.isEmpty()) {
                    System.out.println("No seats available for this flight.");
                    return;
                }

                System.out.print("Enter seat number to choose: ");
                String choice = sc.nextLine();
                if (seatDAO.reserveSeat(flight.getFlightId(), choice, userEmail)) {
                    seatChoice = choice; // success
                } else {
                    System.out.println("❌ Seat not available. Please choose another.");
                }
            }

            String method;
            while (true){
                System.out.println("Ticket Price: ₹" + flight.getPrice());
                System.out.print("Enter Payment Method (UPI/Card): ");
                method = sc.nextLine();
                if(method.equalsIgnoreCase("upi") || method.equalsIgnoreCase("card")) {

                    System.out.print("Confirm Payment (yes/no): ");
                    String confirm = sc.nextLine();

                    if (!confirm.equalsIgnoreCase("yes")) {
                        System.out.println("❌ Payment cancelled. Booking not completed.");
                        seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                        return; // exit method
                    }
                    break;
                }
            }

// === Booking & Payment Transaction ===
            try {
                conn.setAutoCommit(false);
                int bookingId = bookingDAO.insertBookingReturnId(userEmail, flight.getFlightId(), seatChoice);
                if (bookingId < 0) {
                    conn.rollback();
                    System.out.println("Booking failed");
                    seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                    return;
                }
                int paymentId = paymentDAO.insertPayment(bookingId, userEmail, flight.getPrice(), method);
                if (paymentId < 0) {
                    conn.rollback();
                    System.out.println("Payment failed");
                    seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                    return;
                }
                conn.commit();
                System.out.println("✅ Booking confirmed. Booking ID: " + bookingId);
                generateReceipt(userEmail, bookingId, flight, seatChoice, flight.getPrice(), method);
            } catch (Exception ex) {
                conn.rollback();
                seatDAO.releaseSeat(flight.getFlightId(), seatChoice);
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void generateReceipt(String userEmail, int bookingId, model.Flight flight, String seat, double amount, String method) {
        try {
            String filename = userEmail.replace("@","_").replace(".","_") + "_booking_" + bookingId + ".txt";
            FileWriter fw = new FileWriter(filename);
            fw.write("=== Flight Booking Receipt ===\n");
            fw.write("Booking ID: " + bookingId + "\n");
            fw.write("User: " + userEmail + "\n");
            fw.write("Flight: " + flight.getFlightName() + " " + flight.getFromCity() + " -> " + flight.getToCity() + "\n");
            fw.write("Seat: " + seat + "\n");
            fw.write("Takeoff: " + flight.getTakeoffTime() + "\n");
            fw.write("Amount: ₹" + amount + "\n");
            fw.write("Payment Method: " + method + "\n");
            fw.write("===============================\n");
            fw.close();
            System.out.println("Receipt saved as " + filename);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void cancelBookingWithRefund(String userEmail) {
        try (Connection conn = dao.DBConnection.getConnection()) {
            Scanner sc = new Scanner(System.in);
            // show user's bookings
            java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT b.booking_id, b.flight_id, b.seat_number, b.booking_time, f.price FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.user_email = ? AND b.status = 'CONFIRMED'");
            ps.setString(1, userEmail);
            java.sql.ResultSet rs = ps.executeQuery();
            boolean found = false;
            System.out.println("Your active bookings:");
            while (rs.next()) {
                found = true;
                System.out.println("Booking ID: " + rs.getInt("booking_id") + " Flight: " + rs.getInt("flight_id") +
                        " Seat: " + rs.getString("seat_number") + " Price: ₹" + rs.getDouble("price"));
            }
            if (!found) { System.out.println("No active bookings"); return; }
            System.out.print("Enter booking id to cancel: ");
            int bookingId = Integer.parseInt(sc.nextLine());

            try {
                conn.setAutoCommit(false);
                // get payment id
                int paymentId = paymentDAO.getPaymentIdByBooking(bookingId);
                double paid = paymentDAO.getPaymentAmountForBooking(bookingId);
                double refund = paid * 0.85;

                // get seat and flight before update
                BookingDAO.BookingInfo info = bookingDAO.getBookingInfo(bookingId);
                if (info == null) { System.out.println("Booking not found"); conn.rollback(); return; }

                boolean cancelled = bookingDAO.cancelBooking(bookingId, userEmail);
                if (!cancelled) { System.out.println("Cancel failed"); conn.rollback(); return; }

                // insert refund record
                if (paymentId > 0) {
                    paymentDAO.insertRefund(paymentId, userEmail, refund);
                }
                // release seat
                if (info.seatNumber != null) {
                    seatDAO.releaseSeat(info.flightId, info.seatNumber);
                }

                conn.commit();
                System.out.println("Booking cancelled. Refund (85%) ₹" + refund + " recorded.");
            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
