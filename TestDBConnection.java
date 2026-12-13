import util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Simple test class to verify the JDBC connection to MySQL.
 */
public class TestDBConnection {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            if (con != null && !con.isClosed()) {
                System.out.println("Database Connected Successfully!");
            } else {
                System.out.println("Database Connection Failed!");
            }
        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            System.out.println("Details: " + e.getMessage());
        }
    }
}
