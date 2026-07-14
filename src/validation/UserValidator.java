package validation;

import dao.*;

public abstract class UserValidator {

    protected boolean isValidEmail(String email) {
        UserDAO userDAO = new UserDAO();
        if (email == null) {
            System.out.println("❌ Email cannot be null");
            return false;
        }

        // No spaces allowed
        if (email.contains(" ")) {
            System.out.println("❌ Invalid email. Spaces are not allowed.");
            return false;
        }

        boolean hasAt = false;
        boolean hasDotAfterAt = false;
        int atIndex = -1;
        int dotIndex = -1;

        // check for @ and dot position
        for (int i = 0; i < email.length(); i++) {
            char c = email.charAt(i);
            if (c == '@') {
                if (hasAt) { // multiple @ not allowed
                    System.out.println("❌ Invalid email. Multiple '@' not allowed.");
                    return false;
                }
                hasAt = true;
                atIndex = i;
            }
            if (c == '.' && hasAt && i > atIndex) {
                hasDotAfterAt = true;
                dotIndex = i;
            }
        }

        // Must contain @ and . after @
        if (!hasAt || !hasDotAfterAt) {
            System.out.println("❌ Invalid email. Must contain '@' and '.' after '@'");
            return false;
        }

        // Must have at least one alphabet OR digit before @
        boolean validBeforeAt = false;
        for (int i = 0; i < atIndex; i++) {
            char c = email.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                validBeforeAt = true;
                break;
            }
        }
        if (!validBeforeAt) {
            System.out.println("❌ Invalid email. Must contain letters or digits before '@'");
            return false;
        }

        // ✅ At least one alphabet/digit between @ and .
        boolean validBetween = false;
        for (int i = atIndex + 1; i < dotIndex; i++) {
            char c = email.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                validBetween = true;
                break;
            }
        }
        if (!validBetween) {
            System.out.println("❌ Invalid email. Must contain letters or digits between '@' and '.'");
            return false;
        }

        // ✅ NEW: Check extension after last dot
        String extension = email.substring(dotIndex + 1);
        if (extension.length() < 2) {
            System.out.println("❌ Invalid email. Extension must be at least 2 characters (e.g., '.com')");
            return false;
        }
        for (char c : extension.toCharArray()) {
            if (!Character.isLetter(c)) {
                System.out.println("❌ Invalid email. Extension must only contain letters (e.g., 'com', 'org')");
                return false;
            }
        }

        // Database duplicate check
        try {
            if (userDAO.existsByEmail(email)) {
                System.out.println("❌ Email already registered. Please use another one.");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true; // ✅ all checks passed
    }


    protected boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;

        boolean hasLetter = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    protected boolean isValidPhone(String phone) {
        if (phone == null || phone.length() != 10) return false;
        for (char c : phone.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }
}
