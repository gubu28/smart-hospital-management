package com.hospital.util;

import com.hospital.exception.ApplicationException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DBConnection {

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static String dbDriver;
    private static boolean isInMemory = false;

    static {
        loadConfiguration();
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (Exception ignored) {
            // Default settings fallback
        }

        dbDriver = props.getProperty("db.driver", System.getenv().getOrDefault("DB_DRIVER", "com.mysql.cj.jdbc.Driver"));
        dbUrl = props.getProperty("db.url", System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/hospital_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));
        dbUser = props.getProperty("db.user", System.getenv().getOrDefault("DB_USER", "root"));
        dbPassword = props.getProperty("db.password", System.getenv().getOrDefault("DB_PASSWORD", ""));

        try {
            Class.forName(dbDriver);
        } catch (ClassNotFoundException e) {
            // Fallback to SQLite/H2 in-memory mode if MySQL driver is not in classpath or environment
            try {
                Class.forName("org.h2.Driver");
                dbDriver = "org.h2.Driver";
                dbUrl = "jdbc:h2:mem:hospital_db;DB_CLOSE_DELAY=-1;MODE=MySQL";
                dbUser = "sa";
                dbPassword = "";
                isInMemory = true;
            } catch (ClassNotFoundException ex) {
                // If neither driver is loaded, log driver configuration error
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            if (dbUser == null || dbUser.isEmpty()) {
                return DriverManager.getConnection(dbUrl);
            }
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (SQLException e) {
            // Auto fallback to embedded H2 if MySQL server connection fails (for standalone offline execution)
            if (!isInMemory && dbUrl.contains("mysql")) {
                try {
                    Class.forName("org.h2.Driver");
                    dbUrl = "jdbc:h2:mem:hospital_db;DB_CLOSE_DELAY=-1;MODE=MySQL";
                    dbUser = "sa";
                    dbPassword = "";
                    isInMemory = true;
                    Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                    initInMemorySchema(conn);
                    return conn;
                } catch (Exception ex) {
                    throw new ApplicationException("Failed to connect to MySQL database (" + e.getMessage() + ") and embedded fallback failed.", ex);
                }
            }
            throw e;
        }
    }

    public static boolean isInMemoryMode() {
        return isInMemory;
    }

    private static synchronized void initInMemorySchema(Connection conn) {
        // Embedded schema initializer if running without external MySQL database
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    role VARCHAR(20) NOT NULL,
                    active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                
                CREATE TABLE IF NOT EXISTS departments (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    code VARCHAR(20) NOT NULL UNIQUE,
                    name VARCHAR(100) NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS patients (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL UNIQUE,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    phone VARCHAR(15) NOT NULL UNIQUE,
                    dob DATE NOT NULL,
                    gender VARCHAR(10) NOT NULL,
                    blood_group VARCHAR(5) NOT NULL,
                    address TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS doctors (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL UNIQUE,
                    department_id BIGINT NOT NULL,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    license_number VARCHAR(50) NOT NULL UNIQUE,
                    specialization VARCHAR(100) NOT NULL,
                    experience_years INT NOT NULL DEFAULT 0,
                    consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS doctor_availability (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    doctor_id BIGINT NOT NULL,
                    available_date DATE NOT NULL,
                    start_time TIME NOT NULL,
                    end_time TIME NOT NULL,
                    max_patients INT NOT NULL DEFAULT 10,
                    is_booked BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS appointments (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    appointment_number VARCHAR(50) NOT NULL UNIQUE,
                    patient_id BIGINT NOT NULL,
                    doctor_id BIGINT NOT NULL,
                    appointment_date DATE NOT NULL,
                    appointment_time TIME NOT NULL,
                    priority_level VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
                    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
                    reason TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS medical_records (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    appointment_id BIGINT NOT NULL UNIQUE,
                    patient_id BIGINT NOT NULL,
                    doctor_id BIGINT NOT NULL,
                    diagnosis TEXT NOT NULL,
                    symptoms TEXT,
                    treatment_plan TEXT,
                    doctor_notes TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS prescriptions (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    medical_record_id BIGINT NOT NULL UNIQUE,
                    patient_id BIGINT NOT NULL,
                    doctor_id BIGINT NOT NULL,
                    issue_date DATE NOT NULL,
                    notes TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS prescription_items (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    prescription_id BIGINT NOT NULL,
                    medicine_name VARCHAR(100) NOT NULL,
                    dosage VARCHAR(50) NOT NULL,
                    frequency VARCHAR(50) NOT NULL,
                    duration_days INT NOT NULL DEFAULT 1,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS bills (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    appointment_id BIGINT NOT NULL UNIQUE,
                    patient_id BIGINT NOT NULL,
                    consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    medicine_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    test_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    other_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS payments (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    bill_id BIGINT NOT NULL,
                    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
                    amount_paid DECIMAL(10, 2) NOT NULL,
                    payment_method VARCHAR(30) NOT NULL,
                    payment_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
                    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                CREATE TABLE IF NOT EXISTS audit_logs (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT,
                    action VARCHAR(100) NOT NULL,
                    entity_name VARCHAR(50) NOT NULL,
                    entity_id BIGINT,
                    ip_address VARCHAR(45),
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);
        } catch (SQLException ex) {
            // Ignore if schema already created
        }
    }
}
