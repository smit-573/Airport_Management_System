package dao;

import model.User;
import java.sql.*;

public class UserDAO {
    public boolean existsByEmail(String email) throws Exception {
        try (Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users WHERE email = ?")){
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // returns true if any row exists
        }
    }

    public User getByEmailAndPassword(String email, String password) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE email = ? AND password = ?")) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = new User();
                u.setName(rs.getString("name"));
                u.setEmail(rs.getString("email"));
                u.setRole(rs.getString("role"));
                u.setPhone(rs.getString("phone"));
                return u;
            }
        }
        return null;
    }

    public boolean createUser(String name, String email, String password, String phone) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users (name,email,password,role,phone) VALUES (?, ?, ?, 'PASSENGER', ?)")) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, phone);
            return ps.executeUpdate() > 0;
        }
    }
}
