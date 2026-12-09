package dao;

import database.DatabaseManager;
import entity.QuizResult;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for handling quiz_results table operations.
 * Auto-creates the quiz_results table on initialization if it does not exist.
 */
public class QuizResultDAO {

    /**
     * Constructor initializing the table schema if missing.
     */
    public QuizResultDAO() {
        createTableIfMissing();
    }

    private void createTableIfMissing() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS quiz_results ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "user_id INT NOT NULL, "
                + "topic VARCHAR(100) NOT NULL, "
                + "difficulty VARCHAR(50) NOT NULL, "
                + "score INT NOT NULL, "
                + "total_questions INT NOT NULL, "
                + "percentage DOUBLE NOT NULL, "
                + "time_taken INT NOT NULL, " // in seconds
                + "attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
                + ")";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSQL);
            System.out.println("quiz_results table verified/created.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize quiz_results table!");
            e.printStackTrace();
        }
    }

    /**
     * Saves a quiz attempt result in the database.
     *
     * @param result QuizResult entity containing attempt metrics.
     * @return true if save succeeded, false otherwise.
     */
    public boolean save(QuizResult result) {
        String sql = "INSERT INTO quiz_results (user_id, topic, difficulty, score, total_questions, percentage, time_taken) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, result.getUserId());
            ps.setString(2, result.getTopic());
            ps.setString(3, result.getDifficulty());
            ps.setInt(4, result.getScore());
            ps.setInt(5, result.getTotalQuestions());
            ps.setDouble(6, result.getPercentage());
            ps.setInt(7, result.getTimeTaken());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        result.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving quiz result!");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Retrieves all quiz attempts for a specific user.
     */
    public List<QuizResult> getResultsByUserId(int userId) {
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT * FROM quiz_results WHERE user_id = ? ORDER BY attempted_at DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRowToQuizResult(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching quiz results by user!");
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Retrieves the total quizzes attempted by a user.
     */
    public int getTotalQuizzesAttempted(int userId) {
        String sql = "SELECT COUNT(*) FROM quiz_results WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Retrieves the highest score (as percentage) achieved by a user.
     */
    public double getHighestScore(int userId) {
        String sql = "SELECT MAX(percentage) FROM quiz_results WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Retrieves the average score (as percentage) achieved by a user.
     */
    public double getAverageScore(int userId) {
        String sql = "SELECT AVG(percentage) FROM quiz_results WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Retrieves the last quiz attempt details for a user.
     */
    public QuizResult getLastQuiz(int userId) {
        String sql = "SELECT * FROM quiz_results WHERE user_id = ? ORDER BY attempted_at DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToQuizResult(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves the number of distinct DSA topics the user has attempted.
     */
    public int getQuizProgress(int userId) {
        String sql = "SELECT COUNT(DISTINCT topic) FROM quiz_results WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private QuizResult mapRowToQuizResult(ResultSet rs) throws SQLException {
        return new QuizResult(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("topic"),
            rs.getString("difficulty"),
            rs.getInt("score"),
            rs.getInt("total_questions"),
            rs.getDouble("percentage"),
            rs.getInt("time_taken"),
            rs.getTimestamp("attempted_at")
        );
    }
}
