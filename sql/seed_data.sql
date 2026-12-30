-- ============================================================================
-- SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM
-- Seed Data Script (Comprehensive Test Dataset)
-- Password Hash: 'Password@123' (PBKDF2/SHA-256 with Salt or SHA256 test string)
-- ============================================================================

USE hospital_db;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE audit_logs;
TRUNCATE TABLE payments;
TRUNCATE TABLE bills;
TRUNCATE TABLE prescription_items;
TRUNCATE TABLE prescriptions;
TRUNCATE TABLE medical_records;
TRUNCATE TABLE appointments;
TRUNCATE TABLE doctor_availability;
TRUNCATE TABLE doctors;
TRUNCATE TABLE patients;
TRUNCATE TABLE departments;
TRUNCATE TABLE users;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. SEED DATA: users (Password default: 'Password@123' -> Hashed string)
-- ============================================================================
INSERT INTO users (id, email, password_hash, role, active) VALUES
(1, 'admin@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'ADMIN', TRUE),
(2, 'dr.robert@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'DOCTOR', TRUE),
(3, 'dr.sarah@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'DOCTOR', TRUE),
(4, 'dr.michael@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'DOCTOR', TRUE),
(5, 'dr.emily@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'DOCTOR', TRUE),
(6, 'dr.david@hospital.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'DOCTOR', TRUE),
(7, 'john.doe@gmail.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE),
(8, 'alice.smith@gmail.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE),
(9, 'vikram.sharma@yahoo.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE),
(10, 'priya.patel@outlook.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE),
(11, 'rahul.verma@gmail.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE),
(12, 'sneha.reddy@gmail.com', '90f70294e8eac7eb400d23a6792ef608a0d5ead3e4e0861ad29e806a013c518c', 'PATIENT', TRUE);

-- ============================================================================
-- 2. SEED DATA: departments
-- ============================================================================
INSERT INTO departments (id, code, name, description) VALUES
(1, 'CARD', 'Cardiology', 'Heart and cardiovascular system medical diagnosis and care.'),
(2, 'NEUR', 'Neurology', 'Disorders of the brain, spinal cord, and nervous system.'),
(3, 'ORTH', 'Orthopedics', 'Surgical and non-surgical treatment of musculoskeletal system.'),
(4, 'PEDI', 'Pediatrics', 'Comprehensive medical care for infants, children, and adolescents.'),
(5, 'EMER', 'Emergency & Trauma', '24/7 critical emergency response and acute care medicine.');

-- ============================================================================
-- 3. SEED DATA: doctors
-- ============================================================================
INSERT INTO doctors (id, user_id, department_id, first_name, last_name, license_number, specialization, experience_years, consultation_fee) VALUES
(1, 2, 1, 'Robert', 'Chen', 'MED-LIC-88201', 'Interventional Cardiology', 15, 800.00),
(2, 3, 2, 'Sarah', 'Jenkins', 'MED-LIC-90112', 'Pediatric Neurology', 12, 950.00),
(3, 4, 3, 'Michael', 'Ross', 'MED-LIC-77410', 'Joint Replacement & Spine', 18, 750.00),
(4, 5, 4, 'Emily', 'Watson', 'MED-LIC-65499', 'General Pediatrics', 8, 600.00),
(5, 6, 5, 'David', 'Kapur', 'MED-LIC-55102', 'Emergency Medicine & Triage', 14, 1000.00);

-- ============================================================================
-- 4. SEED DATA: patients
-- ============================================================================
INSERT INTO patients (id, user_id, first_name, last_name, phone, dob, gender, blood_group, address) VALUES
(1, 7, 'John', 'Doe', '9876543210', '1988-05-14', 'MALE', 'O+', '42 Park Avenue, New York, NY'),
(2, 8, 'Alice', 'Smith', '9876543211', '1992-11-20', 'FEMALE', 'A+', '108 Baker Street, London, UK'),
(3, 9, 'Vikram', 'Sharma', '9876543212', '1985-03-08', 'MALE', 'B+', '15 MG Road, Bangalore, India'),
(4, 10, 'Priya', 'Patel', '9876543213', '1995-09-30', 'FEMALE', 'AB+', '88 SG Highway, Ahmedabad, India'),
(5, 11, 'Rahul', 'Verma', '9876543214', '1990-07-12', 'MALE', 'O-', '24 Ring Road, Delhi, India'),
(6, 12, 'Sneha', 'Reddy', '9876543215', '1998-01-25', 'FEMALE', 'B-', '5 Jubilee Hills, Hyderabad, India');

-- ============================================================================
-- 5. SEED DATA: doctor_availability
-- ============================================================================
INSERT INTO doctor_availability (id, doctor_id, available_date, start_time, end_time, max_patients, is_booked) VALUES
(1, 1, CURDATE(), '09:00:00', '10:00:00', 5, FALSE),
(2, 1, CURDATE(), '10:00:00', '11:00:00', 5, FALSE),
(3, 2, CURDATE(), '09:30:00', '10:30:00', 4, FALSE),
(4, 3, CURDATE(), '11:00:00', '12:00:00', 6, FALSE),
(5, 4, CURDATE(), '14:00:00', '15:00:00', 5, FALSE),
(6, 5, CURDATE(), '00:00:00', '23:59:59', 50, FALSE),
(7, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '10:00:00', 5, FALSE),
(8, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '11:00:00', 5, FALSE);

-- ============================================================================
-- 6. SEED DATA: appointments
-- ============================================================================
INSERT INTO appointments (id, appointment_number, patient_id, doctor_id, appointment_date, appointment_time, priority_level, status, reason) VALUES
(1, 'APT-20260926-001', 1, 1, CURDATE(), '09:00:00', 'NORMAL', 'COMPLETED', 'Routine hypertension follow-up'),
(2, 'APT-20260926-002', 2, 2, CURDATE(), '09:30:00', 'NORMAL', 'COMPLETED', 'Chronic migraine evaluation'),
(3, 'APT-20260926-003', 3, 5, CURDATE(), '10:15:00', 'CRITICAL', 'IN_PROGRESS', 'Acute chest pain and severe shortness of breath'),
(4, 'APT-20260926-004', 4, 3, CURDATE(), '11:00:00', 'NORMAL', 'SCHEDULED', 'Knee joint pain after workout'),
(5, 'APT-20260926-005', 5, 4, CURDATE(), '14:00:00', 'URGENT', 'SCHEDULED', 'High fever and persistent cough'),
(6, 'APT-20260927-006', 6, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', 'NORMAL', 'SCHEDULED', 'Pre-operative cardiac clearance');

-- ============================================================================
-- 7. SEED DATA: medical_records
-- ============================================================================
INSERT INTO medical_records (id, appointment_id, patient_id, doctor_id, diagnosis, symptoms, treatment_plan, doctor_notes) VALUES
(1, 1, 1, 1, 'Essential Hypertension (Stage 1)', 'Occasional headaches, elevated blood pressure (145/92 mmHg).', 'Sodium restriction, daily aerobic exercise, medication adherence.', 'Patient responded well to Amlodipine 5mg. Schedule blood check in 30 days.'),
(2, 2, 2, 2, 'Chronic Tension-Type Headache', 'Throbbing bilateral head pain, light sensitivity, stress.', 'Stress management, sleep hygiene, rescue medication.', 'Neurological MRI clean. Prescribed prophylactic therapy.');

-- ============================================================================
-- 8. SEED DATA: prescriptions & prescription_items
-- ============================================================================
INSERT INTO prescriptions (id, medical_record_id, patient_id, doctor_id, issue_date, notes) VALUES
(1, 1, 1, 1, CURDATE(), 'Take after meals with plenty of water.'),
(2, 2, 2, 2, CURDATE(), 'Avoid caffeine and bright screens during migraine onset.');

INSERT INTO prescription_items (id, prescription_id, medicine_name, dosage, frequency, duration_days) VALUES
(1, 1, 'Amlodipine Besylate', '5mg', 'Once daily in morning', 30),
(2, 1, 'Telmisartan', '40mg', 'Once daily at night', 30),
(3, 2, 'Sumatriptan Succinate', '50mg', 'As needed for acute onset', 10),
(4, 2, 'Magnesium Glycinate', '400mg', 'Once daily before bed', 60);

-- ============================================================================
-- 9. SEED DATA: bills & payments
-- ============================================================================
INSERT INTO bills (id, appointment_id, patient_id, consultation_fee, medicine_fee, test_fee, other_charges, total_amount, payment_status) VALUES
(1, 1, 1, 800.00, 350.00, 500.00, 50.00, 1700.00, 'PAID'),
(2, 2, 2, 950.00, 600.00, 1200.00, 100.00, 2850.00, 'PAID'),
(3, 3, 3, 1000.00, 0.00, 2500.00, 500.00, 4000.00, 'PENDING');

INSERT INTO payments (id, bill_id, transaction_reference, amount_paid, payment_method, payment_status, payment_date) VALUES
(1, 1, 'TXN-UPI-20260926-8801', 1700.00, 'UPI', 'SUCCESS', CURRENT_TIMESTAMP),
(2, 2, 'TXN-CARD-20260926-9902', 2850.00, 'CARD', 'SUCCESS', CURRENT_TIMESTAMP);

-- ============================================================================
-- 10. SEED DATA: audit_logs
-- ============================================================================
INSERT INTO audit_logs (id, user_id, action, entity_name, entity_id, ip_address) VALUES
(1, 1, 'SYSTEM_INITIALIZATION', 'SYSTEM', 1, '127.0.0.1'),
(2, 7, 'USER_REGISTER', 'users', 7, '192.168.1.10'),
(3, 7, 'BOOK_APPOINTMENT', 'appointments', 1, '192.168.1.10'),
(4, 2, 'ADD_DIAGNOSIS', 'medical_records', 1, '192.168.1.5'),
(5, 7, 'PAYMENT_COMPLETED', 'payments', 1, '192.168.1.10');
