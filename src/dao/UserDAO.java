package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import database.DatabaseManager;
import entity.User;

/**
 * Data Access Object (DAO) for the Users table.
 * Implements CRUD actions using PreparedStatement only.
 */
public class UserDAO {

    /**
     * Inserts a user record into the database.
     *
     * @param user The user object to persist.
     * @return True if insertion succeeded, false otherwise.
     */
    public boolean save(User user) throws SQLException {
        String query = "INSERT INTO users (full_name, email, mobile, college, password_hash) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getMobile());
            ps.setString(4, user.getCollege());
            ps.setString(5, user.getPasswordHash());
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Queries a user record by email.
     *
     * @param email The unique email to search for.
     * @return The User entity, or null if not found.
     */
    public User findByEmail(String email) {
        String query = "SELECT id, full_name, email, mobile, college, password_hash, created_at FROM users WHERE email = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, email);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("mobile"),
                        rs.getString("college"),
                        rs.getString("password_hash"),
                        rs.getTimestamp("created_at")
                    );
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Updates an existing user's details.
     *
     * @param user The user details to update.
     * @return True if update succeeded, false otherwise.
     */
    public boolean update(User user) {
        String query = "UPDATE users SET full_name = ?, mobile = ?, college = ?, password_hash = ? WHERE id = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getMobile());
            ps.setString(3, user.getCollege());
            ps.setString(4, user.getPasswordHash());
            ps.setInt(5, user.getId());
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates only the password hash for a given user email.
     *
     * @param email           The user's email.
     * @param newPasswordHash The newly hashed password string.
     * @return True if updated, false otherwise.
     */
    public boolean updatePassword(String email, String newPasswordHash) {
        String query = "UPDATE users SET password_hash = ? WHERE email = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, newPasswordHash);
            ps.setString(2, email);
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a user by primary key ID.
     *
     * @param id The user ID.
     * @return True if deletion succeeded, false otherwise.
     */
    public boolean delete(int id) throws SQLException {
        String query = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, id);
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }
}
