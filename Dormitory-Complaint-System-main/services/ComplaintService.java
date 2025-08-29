package services;

import db.DBConnection;
import models.Complaint;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintService {

    public static void submitComplaint(int userId, String title, String category, String severity, String description) {
        String getUserQuery = "SELECT room_no, dorm_id FROM users WHERE user_id = ?";
        String insertComplaintQuery = "INSERT INTO complaints (user_id, title, category, severity, description, status, created_at, room_no, dorm_id) " +
                                      "VALUES (?, ?, ?, ?, ?, 'Pending', NOW(), ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement userStmt = conn.prepareStatement(getUserQuery);
             PreparedStatement insertStmt = conn.prepareStatement(insertComplaintQuery)) {

            // Fetch student room_no and dorm_id
            userStmt.setInt(1, userId);
            ResultSet rs = userStmt.executeQuery();
            String roomNo = null;
            int dormId = 0;

            if (rs.next()) {
                roomNo = rs.getString("room_no");
                dormId = rs.getInt("dorm_id");
            }

            // Insert complaint with roomNo and dormId
            insertStmt.setInt(1, userId);
            insertStmt.setString(2, title);
            insertStmt.setString(3, category);
            insertStmt.setString(4, severity);
            insertStmt.setString(5, description);
            insertStmt.setString(6, roomNo);
            insertStmt.setInt(7, dormId);
            insertStmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Complaint> getComplaintsByUser(int userId) {
        List<Complaint> complaints = new ArrayList<>();
        String query = "SELECT * FROM complaints WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Complaint c = new Complaint();
                c.setComplaintId(rs.getInt("complaint_id"));
                c.setUserId(rs.getInt("user_id"));
                c.setTitle(rs.getString("title"));
                c.setCategory(rs.getString("category"));
                c.setSeverity(rs.getString("severity"));
                c.setDescription(rs.getString("description"));
                c.setStatus(rs.getString("status"));
                c.setCreatedAt(rs.getTimestamp("created_at"));
                c.setResolvedAt(rs.getTimestamp("resolved_at"));
                c.setFeedback(rs.getString("feedback"));
                c.setRoomNo(rs.getString("room_no"));       // NEW
                c.setDormId(rs.getInt("dorm_id"));          // NEW
                complaints.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public static void reopenComplaint(int complaintId) {
        String query = "UPDATE complaints SET status = 'Pending', resolved_at = NULL, feedback = NULL WHERE complaint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, complaintId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void submitFeedback(int complaintId, String feedback) {
        String query = "UPDATE complaints SET feedback = ? WHERE complaint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, feedback);
            stmt.setInt(2, complaintId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // New method to get all complaints (for Warden)
    public static List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String query = "SELECT * FROM complaints ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Complaint c = new Complaint();
                c.setComplaintId(rs.getInt("complaint_id"));
                c.setUserId(rs.getInt("user_id"));
                c.setTitle(rs.getString("title"));
                c.setCategory(rs.getString("category"));
                c.setSeverity(rs.getString("severity"));
                c.setDescription(rs.getString("description"));
                c.setStatus(rs.getString("status"));
                c.setCreatedAt(rs.getTimestamp("created_at"));
                c.setResolvedAt(rs.getTimestamp("resolved_at"));
                c.setFeedback(rs.getString("feedback"));
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    // New method to update the status of a complaint (for Warden)
    public static void updateComplaintStatus(int complaintId, String status) {
        String query = "UPDATE complaints SET status = ? WHERE complaint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, status);
            stmt.setInt(2, complaintId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
