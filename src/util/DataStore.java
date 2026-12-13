package util;

import model.Admin;
import model.TollPlaza;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Refactored DataStore helper class.
 *
 * Previously held all application data in ArrayList, HashMap, HashSet, and LinkedHashMap.
 * Now MySQL is the single source of truth—permanent storage is handled by the JDBC
 * repository classes and this class only provides quick access to the active TollPlaza
 * and Admin records from MySQL.
 */
public class DataStore {

    private static DataStore instance;

    private DataStore() {
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    /**
     * Fetches the first admin record from the MySQL admins table.
     */
    public Admin getAdmin() {
        String sql = "SELECT admin_id, username, password, full_name, email, role FROM admins LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Admin(
                        rs.getString("admin_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load admin from MySQL: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Fetches the active toll plaza record from the MySQL toll_plazas table.
     */
    public TollPlaza getActiveTollPlaza() {
        String sql = "SELECT plaza_id, plaza_name, location, highway_number, total_lanes, active_lanes " +
                     "FROM toll_plazas ORDER BY plaza_id LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new TollPlaza(
                        rs.getString("plaza_id"),
                        rs.getString("plaza_name"),
                        rs.getString("location"),
                        rs.getString("highway_number"),
                        rs.getInt("total_lanes"),
                        rs.getInt("active_lanes")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load toll plaza from MySQL: " + e.getMessage(), e);
        }
        return new TollPlaza("TP-101", "Kherki Daula Toll Plaza", "Gurugram, Haryana (NH-48)");
    }
}
