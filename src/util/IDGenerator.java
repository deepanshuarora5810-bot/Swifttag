package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Generates unique IDs for vehicles, FASTag accounts, owners, and transactions.
 * Queries MySQL for the highest existing numeric suffix so IDs never duplicate across restarts.
 */
public class IDGenerator {

    private static int vehicleCounter = 1000;
    private static int fastagCounter = 5000;
    private static int transactionCounter = 100000;
    private static int ownerCounter = 2000;

    private IDGenerator() {
    }

    // Generates unique vehicle ID like VEH-1006
    public static synchronized String generateVehicleId() {
        int dbMax = getMaxNumericSuffix("vehicles", "vehicle_id", "VEH-");
        vehicleCounter = Math.max(vehicleCounter, dbMax) + 1;
        return "VEH-" + vehicleCounter;
    }

    // Generates unique FASTag ID like FTAG-5006
    public static synchronized String generateFastagId() {
        int dbMax = getMaxNumericSuffix("fastag_accounts", "fastag_id", "FTAG-");
        fastagCounter = Math.max(fastagCounter, dbMax) + 1;
        return "FTAG-" + fastagCounter;
    }

    // Generates unique Transaction ID like TXN-100001
    public static synchronized String generateTransactionId() {
        int dbMax = getMaxNumericSuffix("transactions", "transaction_id", "TXN-");
        transactionCounter = Math.max(transactionCounter, dbMax) + 1;
        return "TXN-" + transactionCounter;
    }

    // Generates unique Owner ID like OWN-2001
    public static synchronized String generateOwnerId() {
        int dbMax = getMaxNumericSuffix("vehicle_owners", "owner_id", "OWN-");
        ownerCounter = Math.max(ownerCounter, dbMax) + 1;
        return "OWN-" + ownerCounter;
    }

    // Reads existing IDs with the given prefix and returns the largest trailing number
    private static int getMaxNumericSuffix(String table, String column, String prefix) {
        int max = 0;
        String sql = "SELECT " + column + " FROM " + table + " WHERE " + column + " LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString(1);
                    if (id != null && id.length() > prefix.length()) {
                        String suffix = id.substring(prefix.length());
                        try {
                            int num = Integer.parseInt(suffix);
                            if (num > max) {
                                max = num;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignore non-numeric IDs such as TXN-INIT-01
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
            // Fall back to in-memory counter if DB check fails
        }
        return max;
    }
}
