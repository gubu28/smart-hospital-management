-- ============================================================================
-- SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM
-- Database Schema Definition (MySQL 8.0 Compliant - 3NF Relational Structure)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hospital_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital_db;

-- ----------------------------------------------------------------------------
-- Disable foreign key checks during schema execution
-- ----------------------------------------------------------------------------
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS prescription_items;
DROP TABLE IF EXISTS prescriptions;
DROP TABLE IF EXISTS medical_records;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS doctor_availability;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS users;

DROP VIEW IF EXISTS view_doctor_performance;
DROP VIEW IF EXISTS view_department_revenue;
DROP VIEW IF EXISTS view_patient_medical_summary;
DROP VIEW IF EXISTS view_today_appointments;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. TABLE: users (Authentication & Role Management)
-- ============================================================================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role CHECK (role IN ('PATIENT', 'DOCTOR', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- ============================================================================
-- 2. TABLE: departments (Hospital Clinical Departments)
-- ============================================================================
CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_dept_code ON departments(code);

-- ============================================================================
-- 3. TABLE: patients (Patient Profile Information)
-- ============================================================================
CREATE TABLE patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    dob DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_patient_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_patient_blood CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_patients_phone ON patients(phone);
CREATE INDEX idx_patients_name ON patients(last_name, first_name);

-- ============================================================================
-- 4. TABLE: doctors (Medical Practitioner Details)
-- ============================================================================
CREATE TABLE doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    license_number VARCHAR(50) NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    experience_years INT NOT NULL DEFAULT 0,
    consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doctor_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_doctor_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT chk_doctor_experience CHECK (experience_years >= 0),
    CONSTRAINT chk_doctor_fee CHECK (consultation_fee >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_doctors_specialization ON doctors(specialization);
CREATE INDEX idx_doctors_department ON doctors(department_id);

-- ============================================================================
-- 5. TABLE: doctor_availability (Doctor Duty Schedule & Time Slots)
-- ============================================================================
CREATE TABLE doctor_availability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    max_patients INT NOT NULL DEFAULT 10,
    is_booked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_availability_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    CONSTRAINT uq_doctor_slot UNIQUE (doctor_id, available_date, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_availability_date ON doctor_availability(doctor_id, available_date);

-- ============================================================================
-- 6. TABLE: appointments (Appointment Booking Core Entity)
-- ============================================================================
CREATE TABLE appointments (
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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_app_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    CONSTRAINT chk_app_priority CHECK (priority_level IN ('CRITICAL', 'EMERGENCY', 'URGENT', 'NORMAL')),
    CONSTRAINT chk_app_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_app_date_status ON appointments(appointment_date, status);
CREATE INDEX idx_app_patient ON appointments(patient_id);
CREATE INDEX idx_app_doctor ON appointments(doctor_id);
CREATE INDEX idx_app_priority ON appointments(priority_level);

-- ============================================================================
-- 7. TABLE: medical_records (Diagnosis & Clinical Consultation Notes)
-- ============================================================================
CREATE TABLE medical_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_id BIGINT NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    diagnosis TEXT NOT NULL,
    symptoms TEXT,
    treatment_plan TEXT,
    doctor_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_med_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE,
    CONSTRAINT fk_med_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_med_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_med_patient ON medical_records(patient_id);

-- ============================================================================
-- 8. TABLE: prescriptions (Master Prescription Header)
-- ============================================================================
CREATE TABLE prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id BIGINT NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    issue_date DATE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_presc_medical FOREIGN KEY (medical_record_id) REFERENCES medical_records(id) ON DELETE CASCADE,
    CONSTRAINT fk_presc_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_presc_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 9. TABLE: prescription_items (Prescribed Medication Items)
-- ============================================================================
CREATE TABLE prescription_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    medicine_name VARCHAR(100) NOT NULL,
    dosage VARCHAR(50) NOT NULL,
    frequency VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_item_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE,
    CONSTRAINT chk_item_duration CHECK (duration_days > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_items_prescription ON prescription_items(prescription_id);

-- ============================================================================
-- 10. TABLE: bills (Patient Financial Invoice Header)
-- ============================================================================
CREATE TABLE bills (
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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bill_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE,
    CONSTRAINT fk_bill_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT chk_bill_status CHECK (payment_status IN ('PENDING', 'PAID', 'PARTIAL', 'CANCELLED')),
    CONSTRAINT chk_bill_total CHECK (total_amount >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_bills_status ON bills(payment_status);

-- ============================================================================
-- 11. TABLE: payments (Payment Ledger Transactions)
-- ============================================================================
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_id BIGINT NOT NULL,
    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
    amount_paid DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_bill FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CARD', 'UPI', 'CASH', 'INSURANCE', 'NET_BANKING')),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('SUCCESS', 'FAILED', 'REFUNDED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_payments_bill ON payments(bill_id);

-- ============================================================================
-- 12. TABLE: audit_logs (System Action Audit Trail)
-- ============================================================================
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(50) NOT NULL,
    entity_id BIGINT,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);

-- ============================================================================
-- ANALYTICAL VIEWS FOR REPORTING & DASHBOARDS
-- ============================================================================

-- View 1: Today's Appointments Summary View
CREATE VIEW view_today_appointments AS
SELECT 
    a.id AS appointment_id,
    a.appointment_number,
    a.appointment_date,
    a.appointment_time,
    a.priority_level,
    a.status,
    CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
    p.phone AS patient_phone,
    CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name,
    dept.name AS department_name
FROM appointments a
JOIN patients p ON a.patient_id = p.id
JOIN doctors d ON a.doctor_id = d.id
JOIN departments dept ON d.department_id = dept.id
WHERE a.appointment_date = CURDATE();

-- View 2: Doctor Performance & Workload View
CREATE VIEW view_doctor_performance AS
SELECT 
    d.id AS doctor_id,
    CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name,
    dept.name AS department_name,
    COUNT(a.id) AS total_appointments,
    SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_appointments,
    SUM(CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_appointments,
    COALESCE(SUM(b.total_amount), 0.00) AS total_revenue_generated
FROM doctors d
JOIN departments dept ON d.department_id = dept.id
LEFT JOIN appointments a ON d.id = a.doctor_id
LEFT JOIN bills b ON a.id = b.appointment_id AND b.payment_status = 'PAID'
GROUP BY d.id, d.first_name, d.last_name, dept.name;

-- View 3: Department Revenue & Patient Statistics View
CREATE VIEW view_department_revenue AS
SELECT 
    dept.id AS department_id,
    dept.name AS department_name,
    COUNT(DISTINCT d.id) AS total_doctors,
    COUNT(a.id) AS total_appointments,
    COALESCE(SUM(b.total_amount), 0.00) AS total_revenue
FROM departments dept
LEFT JOIN doctors d ON dept.id = d.department_id
LEFT JOIN appointments a ON d.id = a.doctor_id
LEFT JOIN bills b ON a.id = b.appointment_id AND b.payment_status = 'PAID'
GROUP BY dept.id, dept.name;

-- View 4: Patient Medical Summary View
CREATE VIEW view_patient_medical_summary AS
SELECT 
    p.id AS patient_id,
    CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
    p.blood_group,
    COUNT(mr.id) AS total_visits,
    MAX(mr.created_at) AS last_visit_date
FROM patients p
LEFT JOIN medical_records mr ON p.id = mr.patient_id
GROUP BY p.id, p.first_name, p.last_name, p.blood_group;

-- ============================================================================
-- DATABASE TRIGGERS
-- ============================================================================

DELIMITER //

-- Trigger 1: Auto-calculate Bill Total upon Insert/Update
CREATE TRIGGER trg_calculate_bill_total_insert
BEFORE INSERT ON bills
FOR EACH ROW
BEGIN
    SET NEW.total_amount = NEW.consultation_fee + NEW.medicine_fee + NEW.test_fee + NEW.other_charges;
END;//

CREATE TRIGGER trg_calculate_bill_total_update
BEFORE UPDATE ON bills
FOR EACH ROW
BEGIN
    SET NEW.total_amount = NEW.consultation_fee + NEW.medicine_fee + NEW.test_fee + NEW.other_charges;
END;//

DELIMITER ;
