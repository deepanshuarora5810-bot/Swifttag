package service;

import model.Admin;
import util.DBConnection;
import util.InputValidator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service handling Administrator authentication and password updates using MySQL (admins table).
 */
public class AdminService {

    private Admin currentLoggedInAdmin;

    /**
     * Authenticates administrator against the MySQL admins table.
     */
    public boolean login(String username, String password) {
        if (!InputValidator.isNotBlank(username) || !InputValidator.isNotBlank(password)) {
            return false;
        }
        String sql = "SELECT admin_id, username, password, full_name, email, role " +
                     "FROM admins WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this.currentLoggedInAdmin = new Admin(
                            rs.getString("admin_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("role")
                    );
                    return true;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Admin login database error: " + e.getMessage(), e);
        }
        return false;
    }

    public void logout() {
        this.currentLoggedInAdmin = null;
    }

    public boolean isLoggedIn() {
        return currentLoggedInAdmin != null;
    }

    public Admin getCurrentLoggedInAdmin() {
        return currentLoggedInAdmin;
    }

    /**
     * Updates the logged-in admin's password in MySQL.
     */
    public void updatePassword(String oldPassword, String newPassword) throws IllegalArgumentException {
        if (!isLoggedIn()) {
            throw new IllegalStateException("Admin not logged in.");
        }
        if (!currentLoggedInAdmin.password.equals(oldPassword)) {
            throw new IllegalArgumentException("Current password does not match.");
        }
        if (!InputValidator.isNotBlank(newPassword) || newPassword.trim().length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters long.");
        }

        String updatedPassword = newPassword.trim();
        String sql = "UPDATE admins SET password = ? WHERE admin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, updatedPassword);
            ps.setString(2, currentLoggedInAdmin.adminId);
            ps.executeUpdate();
            currentLoggedInAdmin.password = updatedPassword;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update admin password: " + e.getMessage(), e);
        }
    }
}
