package services;

import db.DBConnection;
import models.User;
import utils.HashUtil;
import java.security.NoSuchAlgorithmException;

import java.sql.*;

public class AuthService {

    // Register a new user
    public static boolean registerUser(User user) {
        String query = "INSERT INTO Users (name, email, role, password, phone, dorm_id, room_no) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            // Hash the password before saving
            String hashedPassword = HashUtil.hashPassword(user.getPassword());

            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole());
            stmt.setString(4, hashedPassword);  // Save the hashed password
            stmt.setString(5, user.getPhone());
            stmt.setInt(6, user.getDormId());
            stmt.setString(7, user.getRoomNo());

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Authenticate user and return User object if valid
    public static User loginUser(String email, String password) {
        String query = "SELECT * FROM Users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedPasswordHash = rs.getString("password");

                // Hash the provided password and compare with the stored hash
                String hashedPassword = HashUtil.hashPassword(password);

                if (hashedPassword.equals(storedPasswordHash)) {
                    // If the password matches, return the User object
                    int userId = rs.getInt("user_id");
                    String name = rs.getString("name");
                    String role = rs.getString("role");
                    String phone = rs.getString("phone");
                    int dormId = rs.getInt("dorm_id");
                    String roomNo = rs.getString("room_no");

                    return new User(userId, name, email, role, password, phone, dormId, roomNo);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return null; // Invalid credentials or password mismatch
    }
}
