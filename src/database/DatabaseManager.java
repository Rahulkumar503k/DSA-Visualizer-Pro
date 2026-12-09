package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections for MySQL.
 * Loads the JDBC driver, handles connection parameters, and runs self-initializing tables schema.
 */
public class DatabaseManager {

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "dsa_visualizer";
    private static final String DB_URL = SERVER_URL + DB_NAME;
    private static final String USER = "root";
    private static String activePassword = "Golukumar@12"; // default empty password

    static {
        try {
            // Load Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Auto initialize database and tables on startup
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found in classpath!");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Failed to initialize database schema!");
            e.printStackTrace();
        }
    }

    // Private constructor to prevent instantiation
    private DatabaseManager() {}

    /**
     * Establishes and returns a connection to the dsa_visualizer MySQL database.
     *
     * @return Connection object.
     * @throws SQLException If database access fails.
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(DB_URL, USER, activePassword);
        } catch (SQLException e) {
            // Try fallback passwords
            if ("".equals(activePassword)) {
                try {
                    Connection conn = DriverManager.getConnection(DB_URL, USER, "root");
                    activePassword = "root";
                    return conn;
                } catch (SQLException ex) {
                    // Ignore fallback failure, throw original exception
                }
            }
            throw e;
        }
    }

    /**
     * Connects to the local MySQL server and initializes the database and required tables.
     */
    public static void initializeDatabase() {
        // First try to connect and create database using current password, otherwise try 'root' password fallback
        boolean dbCreated = false;
        try {
            tryCreateDatabase(activePassword);
            dbCreated = true;
        } catch (SQLException e) {
            if ("".equals(activePassword)) {
                try {
                    tryCreateDatabase("root");
                    activePassword = "root";
                    dbCreated = true;
                } catch (SQLException ex) {
                    System.err.println("Could not create database " + DB_NAME + ". Ensure MySQL is running on localhost:3306.");
                    ex.printStackTrace();
                }
            } else {
                System.err.println("Could not create database " + DB_NAME + ". Ensure MySQL is running on localhost:3306.");
                e.printStackTrace();
            }
        }

        if (!dbCreated) {
            return;
        }
        createTablesIfMissing();
    }

    private static void tryCreateDatabase(String password) throws SQLException {
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }
    }

    // Actual table creation helper
    public static void createTablesIfMissing() {

        // Now connect to the database and create tables
        String createTableSQL = "CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "full_name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) NOT NULL UNIQUE, "
                + "mobile VARCHAR(20) NOT NULL, "
                + "college VARCHAR(150) NOT NULL, "
                + "password_hash VARCHAR(255) NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        String createProgressTableSQL = "CREATE TABLE IF NOT EXISTS user_progress ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "user_id INT NOT NULL, "
                + "category VARCHAR(100) NOT NULL, "
                + "algorithm VARCHAR(100) NOT NULL, "
                + "start_time TIMESTAMP NULL, "
                + "end_time TIMESTAMP NULL, "
                + "total_study_time INT DEFAULT 0, "
                + "completed TINYINT DEFAULT 0, "
                + "activity_date DATE NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(createTableSQL);
            stmt.executeUpdate(createProgressTableSQL);
            System.out.println("Database tables initialized successfully.");
            
        } catch (SQLException e) {
            System.err.println("Failed to execute database schema creation SQL query.");
            e.printStackTrace();
        }
    }
}
