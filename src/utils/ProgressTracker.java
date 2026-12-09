package utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import database.DatabaseManager;
import entity.User;
import service.AuthenticationService;

/**
 * Utility tracker to record Student Progress events and active study durations.
 * Stores records securely to the `user_progress` table.
 */
public class ProgressTracker {
    
    private static String currentCategory = "Dashboard";
    private static String currentAlgorithm = "None";
    private static long lastEventTime = System.currentTimeMillis();
    
    /**
     * Triggered when a visualizer panel card is loaded.
     */
    public static synchronized void onPanelOpened(String category, String defaultAlgo) {
        finalizePreviousInterval();
        currentCategory = category;
        currentAlgorithm = defaultAlgo;
        lastEventTime = System.currentTimeMillis();
        recordEvent("Open Panel", false);
    }
    
    /**
     * Triggered when a student selects an algorithm from a selectors list.
     */
    public static synchronized void onAlgorithmSelected(String category, String algorithm) {
        finalizePreviousInterval();
        currentCategory = category;
        currentAlgorithm = algorithm;
        lastEventTime = System.currentTimeMillis();
        recordEvent("Select Algorithm", false);
    }
    
    /**
     * Triggered when control buttons (Play, Pause, Resume, Reset, Generate) are clicked.
     */
    public static synchronized void onActionTriggered(String action) {
        finalizePreviousInterval();
        lastEventTime = System.currentTimeMillis();
        recordEvent(action, false);
    }
    
    /**
     * Triggered upon clean termination of an algorithm thread or operation.
     */
    public static synchronized void onAlgorithmFinished() {
        finalizePreviousInterval();
        lastEventTime = System.currentTimeMillis();
        recordEvent("Algorithm Finished", true);
    }
    
    /**
     * Triggered when student returns to main dashboard.
     */
    public static synchronized void onDashboardOpened() {
        finalizePreviousInterval();
        currentCategory = "Dashboard";
        currentAlgorithm = "None";
        lastEventTime = System.currentTimeMillis();
    }
    
    private static void finalizePreviousInterval() {
        if ("Dashboard".equalsIgnoreCase(currentCategory) || "None".equalsIgnoreCase(currentAlgorithm)) {
            return;
        }
        long now = System.currentTimeMillis();
        long diffMs = now - lastEventTime;
        int studyTimeSeconds = (int) (diffMs / 1000);
        
        // Guard against massive inactive intervals (max 30 mins study time per interval)
        if (studyTimeSeconds > 1800) {
            studyTimeSeconds = 1800;
        }
        
        if (studyTimeSeconds > 0) {
            saveRecordToDatabase(currentCategory, currentAlgorithm, lastEventTime, now, studyTimeSeconds, false);
        }
    }
    
    private static void recordEvent(String eventType, boolean completed) {
        long now = System.currentTimeMillis();
        saveRecordToDatabase(currentCategory, currentAlgorithm, now, now, 0, completed);
    }
    
    private static void saveRecordToDatabase(String category, String algorithm, long startMs, long endMs, int studyTimeSec, boolean completed) {
        User user = AuthenticationService.getLoggedInUser();
        int userId = (user != null) ? user.getId() : 1;
        
        String query = "INSERT INTO user_progress (user_id, category, algorithm, start_time, end_time, total_study_time, completed, activity_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
             
             ps.setInt(1, userId);
             ps.setString(2, category);
             ps.setString(3, algorithm);
             ps.setTimestamp(4, new Timestamp(startMs));
             ps.setTimestamp(5, new Timestamp(endMs));
             ps.setInt(6, studyTimeSec);
             ps.setInt(7, completed ? 1 : 0);
             ps.setDate(8, Date.valueOf(LocalDate.now()));
             
             ps.executeUpdate();
             
        } catch (SQLException e) {
             System.err.println("Error saving progress event: " + e.getMessage());
             e.printStackTrace();
        }
    }
}
