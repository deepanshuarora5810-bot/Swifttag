package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Simple Core Java JDBC connection class for connecting the FASTag project to MySQL.
 *
 * Reads database credentials from environment variables (DB_URL, DB_USER, DB_PASSWORD)
 * if they are set, otherwise falls back to simple default values.
 */
public class DBConnection {

    // Default connection details (always pass DB_PASSWORD via environment variable)
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/college";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL = getEnvOrDefault("DB_URL", DEFAULT_URL);
    private static final String USERNAME = getEnvOrDefault("DB_USER", DEFAULT_USER);
    private static final String PASSWORD = getEnvOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);

    // Helper method to read an environment variable or use a default value
    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        return defaultValue;
    }

    /**
     * Opens and returns a new Connection to the MySQL database.
     *
     * @return active Connection object
     * @throws SQLException if the database connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC Driver class (optional in JDBC 4+, kept explicit for clarity)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j JAR to the classpath.", e);
        }

        // Open and return a connection using DriverManager
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Simple helper to test if the database is reachable.
     *
     * @return true if connection succeeded, false otherwise
     */
    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            return false;
        }
    }
}
