-- =====================================================================
-- FASTag Toll Management System - MySQL Database Schema & Sample Data
-- Database: college (Host: localhost, Port: 3306, User: root)
-- Note: Safe to run multiple times (uses IF NOT EXISTS & INSERT IGNORE).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS college;
USE college;

-- 1. Vehicle Owners Table
CREATE TABLE IF NOT EXISTS vehicle_owners (
    owner_id       VARCHAR(20)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    mobile_number  VARCHAR(15)  DEFAULT NULL,
    email          VARCHAR(100) DEFAULT NULL,
    address        VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (owner_id)
);

-- 2. Vehicles Table (stores Car, Bike, Bus, Truck details)
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id          VARCHAR(20) NOT NULL,
    registration_number VARCHAR(20) NOT NULL,
    vehicle_type        VARCHAR(20) NOT NULL,
    owner_id            VARCHAR(20) DEFAULT NULL,
    registration_date   DATETIME    DEFAULT CURRENT_TIMESTAMP,
    seating_capacity    INT         DEFAULT NULL,
    fuel_type           VARCHAR(30) DEFAULT NULL,
    engine_cc           INT         DEFAULT NULL,
    passenger_capacity  INT         DEFAULT NULL,
    category            VARCHAR(50) DEFAULT NULL,
    axle_count          INT         DEFAULT NULL,
    load_capacity_tons  DOUBLE      DEFAULT NULL,
    PRIMARY KEY (vehicle_id),
    UNIQUE KEY uk_vehicle_reg (registration_number),
    KEY idx_vehicle_owner (owner_id),
    CONSTRAINT fk_vehicles_owner FOREIGN KEY (owner_id) REFERENCES vehicle_owners (owner_id)
);

-- 3. FASTag Accounts Table
CREATE TABLE IF NOT EXISTS fastag_accounts (
    fastag_id          VARCHAR(20)   NOT NULL,
    vehicle_reg_number VARCHAR(20)   NOT NULL,
    balance            DECIMAL(12,2) DEFAULT 0.00,
    status             VARCHAR(20)   DEFAULT 'ACTIVE',
    created_date       DATETIME      DEFAULT CURRENT_TIMESTAMP,
    last_updated_date  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (fastag_id),
    UNIQUE KEY uk_fastag_vehicle (vehicle_reg_number),
    CONSTRAINT fk_fastag_vehicle FOREIGN KEY (vehicle_reg_number) REFERENCES vehicles (registration_number)
);

-- 4. Toll Plazas Table
CREATE TABLE IF NOT EXISTS toll_plazas (
    plaza_id       VARCHAR(20)  NOT NULL,
    plaza_name     VARCHAR(100) NOT NULL,
    location       VARCHAR(150) DEFAULT NULL,
    highway_number VARCHAR(30)  DEFAULT NULL,
    total_lanes    INT          DEFAULT 0,
    active_lanes   INT          DEFAULT 0,
    PRIMARY KEY (plaza_id)
);

-- 5. Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id     VARCHAR(30)   NOT NULL,
    fastag_id          VARCHAR(20)   NOT NULL,
    vehicle_reg_number VARCHAR(20)   NOT NULL,
    transaction_type   VARCHAR(30)   DEFAULT NULL,
    amount             DECIMAL(12,2) NOT NULL,
    balance_after      DECIMAL(12,2) DEFAULT NULL,
    transaction_time   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    status             VARCHAR(20)   DEFAULT 'SUCCESS',
    remarks            VARCHAR(255)  DEFAULT NULL,
    plaza_id           VARCHAR(20)   DEFAULT NULL,
    PRIMARY KEY (transaction_id),
    KEY idx_transaction_fastag (fastag_id),
    KEY idx_transaction_vehicle (vehicle_reg_number),
    KEY idx_transaction_date (transaction_time),
    KEY idx_transaction_plaza (plaza_id),
    CONSTRAINT fk_txn_fastag FOREIGN KEY (fastag_id) REFERENCES fastag_accounts (fastag_id),
    CONSTRAINT fk_txn_vehicle FOREIGN KEY (vehicle_reg_number) REFERENCES vehicles (registration_number),
    CONSTRAINT fk_txn_plaza FOREIGN KEY (plaza_id) REFERENCES toll_plazas (plaza_id)
);

-- 6. Blacklisted Vehicles Table
CREATE TABLE IF NOT EXISTS blacklisted_vehicles (
    vehicle_reg_number VARCHAR(20)  NOT NULL,
    reason             VARCHAR(255) DEFAULT NULL,
    blacklisted_date   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (vehicle_reg_number),
    CONSTRAINT fk_blacklist_vehicle FOREIGN KEY (vehicle_reg_number) REFERENCES vehicles (registration_number)
);

-- 7. Admins Table
CREATE TABLE IF NOT EXISTS admins (
    admin_id  VARCHAR(20)  NOT NULL,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) DEFAULT NULL,
    email     VARCHAR(100) DEFAULT NULL,
    role      VARCHAR(50)  DEFAULT NULL,
    PRIMARY KEY (admin_id),
    UNIQUE KEY uk_admin_username (username)
);

-- =====================================================================
-- SAMPLE DATA (INSERT IGNORE prevents duplicates when re-run)
-- =====================================================================

-- Admin
INSERT IGNORE INTO admins (admin_id, username, password, full_name, email, role) VALUES
('ADM-001', 'admin', 'admin123', 'Chief Toll Administrator', 'admin@fastag.gov.in', 'ADMIN');

-- Toll Plaza
INSERT IGNORE INTO toll_plazas (plaza_id, plaza_name, location, highway_number, total_lanes, active_lanes) VALUES
('TP-101', 'Kherki Daula Toll Plaza', 'Gurugram, Haryana (NH-48)', 'NH-48', 8, 8);

-- Vehicle Owners
INSERT IGNORE INTO vehicle_owners (owner_id, name, mobile_number, email, address) VALUES
('OWN-101', 'Rahul Sharma',          '9876543210', 'rahul@example.com', 'New Delhi'),
('OWN-102', 'Priya Patel',           '9811223344', 'priya@example.com', 'Ahmedabad'),
('OWN-103', 'Intercity Travels Ltd', '9922334455', 'info@travels.com',  'Jaipur'),
('OWN-104', 'National Logistics',    '9711556677', 'ops@natlog.in',     'Mumbai'),
('OWN-105', 'Amit Verma',            '9654123987', 'amit@test.com',     'Chandigarh');

-- Vehicles (Car, Bike, Bus, Truck, and Blacklisted Car)
INSERT IGNORE INTO vehicles
    (vehicle_id, registration_number, vehicle_type, owner_id, seating_capacity, fuel_type, engine_cc, passenger_capacity, category, axle_count, load_capacity_tons)
VALUES
    ('VEH-1001', 'DL01AB1234', 'CAR',   'OWN-101', 5,    'Petrol', NULL, NULL, NULL,              NULL, NULL),
    ('VEH-1002', 'GJ01XY9876', 'BIKE',  'OWN-102', NULL, NULL,     220,  NULL, NULL,              NULL, NULL),
    ('VEH-1003', 'RJ14PA3344', 'BUS',   'OWN-103', NULL, NULL,     NULL, 50,   'Interstate Volvo', NULL, NULL),
    ('VEH-1004', 'MH12TR5566', 'TRUCK', 'OWN-104', NULL, NULL,     NULL, NULL, NULL,              6,    25.0),
    ('VEH-1005', 'CH01BL9999', 'CAR',   'OWN-105', 5,    'Diesel', NULL, NULL, NULL,              NULL, NULL);

-- FASTag Accounts
INSERT IGNORE INTO fastag_accounts (fastag_id, vehicle_reg_number, balance, status) VALUES
('FTAG-5001', 'DL01AB1234', 500.00,  'ACTIVE'),
('FTAG-5002', 'GJ01XY9876', 150.00,  'ACTIVE'),
('FTAG-5003', 'RJ14PA3344', 800.00,  'ACTIVE'),
('FTAG-5004', 'MH12TR5566', 50.00,   'ACTIVE'),
('FTAG-5005', 'CH01BL9999', 1000.00, 'ACTIVE');

-- Blacklisted Vehicle
INSERT IGNORE INTO blacklisted_vehicles (vehicle_reg_number, reason) VALUES
('CH01BL9999', 'Traffic Police Notice - Stolen Vehicle Alert');

-- Initial Transactions (plaza_id is NULL for online wallet recharges)
INSERT IGNORE INTO transactions
    (transaction_id, fastag_id, vehicle_reg_number, transaction_type, amount, balance_after, status, remarks, plaza_id)
VALUES
    ('TXN-INIT-01', 'FTAG-5001', 'DL01AB1234', 'RECHARGE', 500.00, 500.00, 'SUCCESS', 'Initial Account Setup Balance', NULL),
    ('TXN-INIT-02', 'FTAG-5003', 'RJ14PA3344', 'RECHARGE', 800.00, 800.00, 'SUCCESS', 'Initial Account Setup Balance', NULL);
