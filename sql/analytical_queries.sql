-- ============================================================================
-- SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM
-- Analytical SQL Queries (Basic, Advanced, Aggregations, Joins & Transactions)
-- ============================================================================

USE hospital_db;

-- ----------------------------------------------------------------------------
-- 1. BASIC & FILTERING QUERIES
-- ----------------------------------------------------------------------------

-- Q1. Search doctors by specialization and fee threshold
SELECT id, CONCAT('Dr. ', first_name, ' ', last_name) AS doctor_name, specialization, experience_years, consultation_fee
FROM doctors
WHERE specialization LIKE '%Cardiology%' OR specialization LIKE '%Neurology%'
  AND consultation_fee <= 1000.00
ORDER BY consultation_fee ASC;

-- Q2. Fetch pending appointments for today
SELECT appointment_number, patient_id, doctor_id, appointment_time, priority_level, status
FROM appointments
WHERE appointment_date = CURDATE()
  AND status IN ('SCHEDULED', 'IN_PROGRESS')
ORDER BY FIELD(priority_level, 'CRITICAL', 'EMERGENCY', 'URGENT', 'NORMAL'), appointment_time ASC;


-- ----------------------------------------------------------------------------
-- 2. AGGREGATION & GROUP BY QUERIES
-- ----------------------------------------------------------------------------

-- Q3. Department-wise doctor count, total appointments, and average consultation fee
SELECT 
    dept.name AS department_name,
    COUNT(DISTINCT d.id) AS doctor_count,
    COUNT(a.id) AS total_appointments,
    ROUND(AVG(d.consultation_fee), 2) AS avg_consultation_fee
FROM departments dept
LEFT JOIN doctors d ON dept.id = d.department_id
LEFT JOIN appointments a ON d.id = a.doctor_id
GROUP BY dept.id, dept.name
HAVING COUNT(DISTINCT d.id) > 0
ORDER BY total_appointments DESC;

-- Q4. Doctor-wise appointment distribution and status summary
SELECT 
    CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name,
    COUNT(a.id) AS total_booked,
    SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count,
    SUM(CASE WHEN a.status = 'SCHEDULED' THEN 1 ELSE 0 END) AS scheduled_count,
    SUM(CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_count
FROM doctors d
LEFT JOIN appointments a ON d.id = a.doctor_id
GROUP BY d.id, d.first_name, d.last_name
ORDER BY total_booked DESC;


-- ----------------------------------------------------------------------------
-- 3. JOINS & SUBQUERIES
-- ----------------------------------------------------------------------------

-- Q5. Complex Multi-Table Join: Patient Appointment, Diagnosis, Prescription & Bill Detail
SELECT 
    a.appointment_number,
    a.appointment_date,
    CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
    p.phone AS patient_phone,
    CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name,
    dept.name AS department_name,
    mr.diagnosis,
    b.total_amount AS invoice_total,
    b.payment_status
FROM appointments a
INNER JOIN patients p ON a.patient_id = p.id
INNER JOIN doctors d ON a.doctor_id = d.id
INNER JOIN departments dept ON d.department_id = dept.id
LEFT JOIN medical_records mr ON a.id = mr.appointment_id
LEFT JOIN bills b ON a.id = b.appointment_id
WHERE a.status = 'COMPLETED'
ORDER BY a.appointment_date DESC;

-- Q6. Subquery: Find patients who have paid more than the average hospital bill
SELECT 
    p.id AS patient_id,
    CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
    p.phone,
    b.total_amount
FROM patients p
JOIN bills b ON p.id = b.patient_id
WHERE b.total_amount > (
    SELECT AVG(total_amount) 
    FROM bills 
    WHERE payment_status = 'PAID'
)
AND b.payment_status = 'PAID';

-- Q7. Subquery with NOT IN: Find doctors with zero appointments today
SELECT id, CONCAT('Dr. ', first_name, ' ', last_name) AS doctor_name, specialization
FROM doctors
WHERE id NOT IN (
    SELECT DISTINCT doctor_id 
    FROM appointments 
    WHERE appointment_date = CURDATE()
);


-- ----------------------------------------------------------------------------
-- 4. ANALYTICAL VIEWS EXECUTIONS
-- ----------------------------------------------------------------------------

-- Q8. Fetch today's real-time queue from View
SELECT * FROM view_today_appointments;

-- Q9. Fetch doctor workload & revenue summary from View
SELECT * FROM view_doctor_performance;

-- Q10. Fetch department statistics from View
SELECT * FROM view_department_revenue;


-- ----------------------------------------------------------------------------
-- 5. ACID TRANSACTION DEMONSTRATION SCRIPT
-- ----------------------------------------------------------------------------

-- Demonstrates atomic appointment booking + bill initialization
START TRANSACTION;

-- Step 1: Insert new appointment
INSERT INTO appointments (appointment_number, patient_id, doctor_id, appointment_date, appointment_time, priority_level, status, reason)
VALUES ('APT-20260926-DEMO', 1, 2, CURDATE(), '16:00:00', 'NORMAL', 'SCHEDULED', 'Routine follow-up');

-- Step 2: Retrieve generated appointment ID (via LAST_INSERT_ID in script or application)
-- Step 3: Insert corresponding bill record
INSERT INTO bills (appointment_id, patient_id, consultation_fee, medicine_fee, test_fee, other_charges, payment_status)
VALUES (LAST_INSERT_ID(), 1, 950.00, 0.00, 0.00, 0.00, 'PENDING');

-- Step 4: Record audit log
INSERT INTO audit_logs (user_id, action, entity_name, entity_id, ip_address)
VALUES (7, 'CREATE_APPOINTMENT_TRANSACTION', 'appointments', LAST_INSERT_ID(), '127.0.0.1');

-- Commit transaction on success
COMMIT;
-- (ROLLBACK; -- if error occurs)
