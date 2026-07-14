package service;

import validation.*;
import dao.UserDAO;
import model.User;
import java.util.Scanner;

public class UserService extends UserValidator {
    private UserDAO userDAO = new UserDAO();
    private Scanner sc = new Scanner(System.in);

    public User getValidatedUserInput() {
        System.out.print("Name: ");
        String name = sc.nextLine();

        String email;
        while (true) {
            System.out.print("Email: ");
            String xmail=sc.nextLine();
            email =xmail.toLowerCase();
            if (!isValidEmail(email)) {
                System.out.println("");
            }
            else{
                break;
            }
        }

        String password;
        do {
            System.out.print("Password: ");
            password = sc.nextLine();
            if (!isValidPassword(password)) {
                System.out.println(" ❌ Password must be at least 8 characters long and contain letters + digits.");
            }
        } while (!isValidPassword(password));

        String phone;
        do {
            System.out.print("Phone: ");
            phone = sc.nextLine();
            if (!isValidPhone(phone)) {
                System.out.println("❌ Phone must be exactly 10 digits.");
            }
        } while (!isValidPhone(phone));

        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        u.setPhone(phone);
        u.setRole("PASSENGER");
        return u;
    }

    public boolean registerUser(User u) throws Exception {
        return userDAO.createUser(u.getName(), u.getEmail(), u.getPassword(), u.getPhone());
    }
}
