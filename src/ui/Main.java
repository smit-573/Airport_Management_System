package ui;

import dao.UserDAO;
import model.User;
import service.*;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception{
        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();
        FlightService flightService = new FlightService();
        BookingService bookingService = new BookingService();

        while (true) {
            System.out.println("\n=== AIRPORT SYSTEM ===");
            System.out.println("1. Login");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
           String ch = sc.nextLine();
            if (ch.equals("1")) {
                System.out.print("Email: ");
                String xemail=sc.nextLine();
                String email = xemail.toLowerCase();
                System.out.print("Password: ");
                String pass = sc.nextLine();
                try {
                   User u = userDAO.getByEmailAndPassword(email, pass);
                    if (u == null) { System.out.println("Invalid credentials"); continue; }
                    if ("ADMIN".equalsIgnoreCase(u.getRole())) {
                        AdminMenu.show(u.getEmail());
                    } else {
                        // load flights into dll
                        flightService.loadUpcomingToList();
                        PassengerMenu.show(u.getName(),u.getEmail(), bookingService, flightService);
                    }
                } catch (Exception e) { e.printStackTrace(); }
            } else if (ch.equals("2")) {
                UserService userService = new UserService();
                User u = userService.getValidatedUserInput(); // handles all checks inside

                try {
                    if (userService.registerUser(u))
                        System.out.println("✅ Signup success");
                    else
                        System.out.println("❌ Signup failed");
                } catch (Exception e) { e.printStackTrace(); }
            }
            else if(ch.equals("3")){
                break;
            }
            else {
                System.out.println("❌ Invalid choice, try again.");
            }
        }
        sc.close();
    }
}
