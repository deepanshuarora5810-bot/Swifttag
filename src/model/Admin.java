package model;

import java.io.Serializable;

/**
 * Represents an Administrator with credentials and privileges.
 * Direct public attribute access is used without encapsulation.
 */
public class Admin implements Serializable {
    private static final long serialVersionUID = 1L;

    public String adminId;
    public String username;
    public String password;
    public String fullName;
    public String email;
    public String role;

    public Admin() {
    }

    public Admin(String adminId, String username, String password, String fullName) {
        this(adminId, username, password, fullName, "admin@fastag.gov.in", "SUPER_ADMIN");
    }

    public Admin(String adminId, String username, String password, String fullName, String email, String role) {
        this.adminId = adminId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    /**
     * Authenticate admin credentials.
     * @param inputUser provided username
     * @param inputPass provided password
     * @return true if credentials match
     */
    public boolean authenticate(String inputUser, String inputPass) {
        if (inputUser == null || inputPass == null) return false;
        return this.username.equals(inputUser.trim()) && this.password.equals(inputPass.trim());
    }

    // Simple check to match admin by username
    public boolean isSameAdmin(String user) {
        if (this.username == null || user == null) {
            return false;
        }
        return this.username.equalsIgnoreCase(user.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Admin) {
            Admin admin = (Admin) o;
            if (this.username != null) {
                return this.username.equalsIgnoreCase(admin.username);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.username != null ? this.username.toUpperCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Role: %s", adminId, fullName, username, role);
    }
}
