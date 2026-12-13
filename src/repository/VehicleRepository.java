package repository;

import model.*;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Repository layer for Vehicle and VehicleOwner tables in MySQL.
 * All permanent data is stored in MySQL instead of Java Collections.
 */
public class VehicleRepository {

    private static final String BASE_SELECT =
            "SELECT v.vehicle_id, v.registration_number, v.vehicle_type, v.owner_id, v.registration_date, " +
            "       v.seating_capacity, v.fuel_type, v.engine_cc, v.passenger_capacity, v.category, " +
            "       v.axle_count, v.load_capacity_tons, " +
            "       o.name AS owner_name, o.mobile_number, o.email, o.address " +
            "FROM vehicles v " +
            "LEFT JOIN vehicle_owners o ON v.owner_id = o.owner_id ";

    /**
     * Adds a new vehicle (and its owner) to MySQL, or updates it if it already exists.
     */
    public void save(Vehicle vehicle) {
        if (vehicle == null) {
            return;
        }
        if (existsByRegistrationNumber(vehicle.registrationNumber)) {
            update(vehicle);
            return;
        }

        String insertOwnerSql =
                "INSERT INTO vehicle_owners (owner_id, name, mobile_number, email, address) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE name = VALUES(name), mobile_number = VALUES(mobile_number), " +
                "email = VALUES(email), address = VALUES(address)";

        String insertVehicleSql =
                "INSERT INTO vehicles (vehicle_id, registration_number, vehicle_type, owner_id, registration_date, " +
                "seating_capacity, fuel_type, engine_cc, passenger_capacity, category, axle_count, load_capacity_tons) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            // Use a JDBC transaction so owner and vehicle are saved together
            con.setAutoCommit(false);

            String ownerId = null;
            if (vehicle.owner != null) {
                ownerId = vehicle.owner.ownerId;
                try (PreparedStatement psOwner = con.prepareStatement(insertOwnerSql)) {
                    psOwner.setString(1, vehicle.owner.ownerId);
                    psOwner.setString(2, vehicle.owner.name);
                    psOwner.setString(3, vehicle.owner.mobileNumber);
                    psOwner.setString(4, vehicle.owner.email);
                    psOwner.setString(5, vehicle.owner.address);
                    psOwner.executeUpdate();
                }
            }

            try (PreparedStatement psVehicle = con.prepareStatement(insertVehicleSql)) {
                psVehicle.setString(1, vehicle.vehicleId);
                psVehicle.setString(2, vehicle.registrationNumber.toUpperCase().trim());
                psVehicle.setString(3, vehicle.vehicleType.toUpperCase().trim());
                psVehicle.setString(4, ownerId);
                psVehicle.setTimestamp(5, vehicle.registrationDate != null
                        ? Timestamp.valueOf(vehicle.registrationDate)
                        : new Timestamp(System.currentTimeMillis()));

                setSubtypeColumns(psVehicle, 6, vehicle);
                psVehicle.executeUpdate();
            }

            con.commit();
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new RuntimeException("Failed to save vehicle: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    /**
     * Updates an existing vehicle and its owner details in MySQL.
     */
    public boolean update(Vehicle vehicle) {
        if (vehicle == null) {
            return false;
        }

        String updateOwnerSql =
                "UPDATE vehicle_owners SET name = ?, mobile_number = ?, email = ?, address = ? WHERE owner_id = ?";

        String updateVehicleSql =
                "UPDATE vehicles SET vehicle_type = ?, seating_capacity = ?, fuel_type = ?, " +
                "engine_cc = ?, passenger_capacity = ?, category = ?, axle_count = ?, load_capacity_tons = ? " +
                "WHERE registration_number = ?";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            if (vehicle.owner != null && vehicle.owner.ownerId != null) {
                try (PreparedStatement psOwner = con.prepareStatement(updateOwnerSql)) {
                    psOwner.setString(1, vehicle.owner.name);
                    psOwner.setString(2, vehicle.owner.mobileNumber);
                    psOwner.setString(3, vehicle.owner.email);
                    psOwner.setString(4, vehicle.owner.address);
                    psOwner.setString(5, vehicle.owner.ownerId);
                    psOwner.executeUpdate();
                }
            }

            int rowsUpdated;
            try (PreparedStatement psVehicle = con.prepareStatement(updateVehicleSql)) {
                psVehicle.setString(1, vehicle.vehicleType.toUpperCase().trim());
                setSubtypeColumns(psVehicle, 2, vehicle);
                psVehicle.setString(9, vehicle.registrationNumber.toUpperCase().trim());
                rowsUpdated = psVehicle.executeUpdate();
            }

            con.commit();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new RuntimeException("Failed to update vehicle: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    /**
     * Finds a vehicle by its registration number.
     */
    public Vehicle findByRegistrationNumber(String regNumber) {
        if (regNumber == null) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE UPPER(v.registration_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToVehicle(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find vehicle by registration number: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Finds a vehicle by its vehicle_id.
     */
    public Vehicle findById(String vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE UPPER(v.vehicle_id) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vehicleId.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToVehicle(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find vehicle by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all vehicles from MySQL ordered by vehicle_id.
     */
    public List<Vehicle> findAll() {
        List<Vehicle> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY v.vehicle_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToVehicle(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all vehicles: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Checks if a vehicle with the given registration number exists in MySQL.
     */
    public boolean existsByRegistrationNumber(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String sql = "SELECT 1 FROM vehicles WHERE UPPER(registration_number) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNumber.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check vehicle existence: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a vehicle and its dependent records (transactions, blacklist, FASTag) in one transaction.
     */
    public boolean deleteByRegistrationNumber(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String clean = regNumber.toUpperCase().trim();

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Delete child rows first to respect Foreign Key constraints
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM transactions WHERE UPPER(vehicle_reg_number) = ?")) {
                ps.setString(1, clean);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM blacklisted_vehicles WHERE UPPER(vehicle_reg_number) = ?")) {
                ps.setString(1, clean);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM fastag_accounts WHERE UPPER(vehicle_reg_number) = ?")) {
                ps.setString(1, clean);
                ps.executeUpdate();
            }

            int deleted;
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM vehicles WHERE UPPER(registration_number) = ?")) {
                ps.setString(1, clean);
                deleted = ps.executeUpdate();
            }

            con.commit();
            return deleted > 0;
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new RuntimeException("Failed to delete vehicle: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    /**
     * Returns total number of vehicles stored in MySQL.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM vehicles";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count vehicles: " + e.getMessage(), e);
        }
        return 0;
    }

    // Helper: fills subtype-specific columns (Car/Bike/Bus/Truck) into PreparedStatement
    private void setSubtypeColumns(PreparedStatement ps, int startIndex, Vehicle vehicle) throws SQLException {
        // Default all 7 optional columns to NULL first
        ps.setNull(startIndex, Types.INTEGER);      // seating_capacity
        ps.setNull(startIndex + 1, Types.VARCHAR);  // fuel_type
        ps.setNull(startIndex + 2, Types.INTEGER);  // engine_cc
        ps.setNull(startIndex + 3, Types.INTEGER);  // passenger_capacity
        ps.setNull(startIndex + 4, Types.VARCHAR);  // category
        ps.setNull(startIndex + 5, Types.INTEGER);  // axle_count
        ps.setNull(startIndex + 6, Types.DOUBLE);   // load_capacity_tons

        if (vehicle instanceof Car) {
            Car car = (Car) vehicle;
            ps.setInt(startIndex, car.seatingCapacity);
            ps.setString(startIndex + 1, car.fuelType);
        } else if (vehicle instanceof Bike) {
            Bike bike = (Bike) vehicle;
            ps.setInt(startIndex + 2, bike.engineCc);
        } else if (vehicle instanceof Bus) {
            Bus bus = (Bus) vehicle;
            ps.setInt(startIndex + 3, bus.passengerCapacity);
            ps.setString(startIndex + 4, bus.category);
        } else if (vehicle instanceof Truck) {
            Truck truck = (Truck) vehicle;
            ps.setInt(startIndex + 5, truck.axleCount);
            ps.setDouble(startIndex + 6, truck.loadCapacityTons);
        }
    }

    // Helper: converts a ResultSet row back into the proper Vehicle subclass (Car/Bike/Bus/Truck)
    private Vehicle mapRowToVehicle(ResultSet rs) throws SQLException {
        String vehicleId = rs.getString("vehicle_id");
        String regNumber = rs.getString("registration_number");
        String type = rs.getString("vehicle_type");
        String ownerId = rs.getString("owner_id");
        Timestamp regTs = rs.getTimestamp("registration_date");

        VehicleOwner owner = null;
        if (ownerId != null) {
            owner = new VehicleOwner(
                    ownerId,
                    rs.getString("owner_name"),
                    rs.getString("mobile_number"),
                    rs.getString("email"),
                    rs.getString("address")
            );
        }

        Vehicle vehicle;
        String typeUpper = type != null ? type.toUpperCase().trim() : "CAR";
        switch (typeUpper) {
            case "BIKE": {
                int cc = rs.getInt("engine_cc");
                vehicle = new Bike(vehicleId, regNumber, owner, rs.wasNull() ? 150 : cc);
                break;
            }
            case "BUS": {
                int cap = rs.getInt("passenger_capacity");
                if (rs.wasNull()) cap = 40;
                String cat = rs.getString("category");
                vehicle = new Bus(vehicleId, regNumber, owner, cap, cat != null ? cat : "Commercial");
                break;
            }
            case "TRUCK": {
                int axles = rs.getInt("axle_count");
                if (rs.wasNull()) axles = 2;
                double load = rs.getDouble("load_capacity_tons");
                if (rs.wasNull()) load = 10.0;
                vehicle = new Truck(vehicleId, regNumber, owner, axles, load);
                break;
            }
            case "CAR":
            default: {
                int seats = rs.getInt("seating_capacity");
                if (rs.wasNull()) seats = 5;
                String fuel = rs.getString("fuel_type");
                vehicle = new Car(vehicleId, regNumber, owner, seats, fuel != null ? fuel : "Petrol");
                break;
            }
        }

        if (regTs != null) {
            vehicle.registrationDate = regTs.toLocalDateTime();
        }
        return vehicle;
    }

    private void rollbackQuietly(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
