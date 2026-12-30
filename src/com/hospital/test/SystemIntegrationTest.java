package com.hospital.test;

import com.hospital.dao.*;
import com.hospital.dao.impl.*;
import com.hospital.dsa.*;
import com.hospital.exception.*;
import com.hospital.model.*;
import com.hospital.security.PasswordHasher;
import com.hospital.service.*;
import com.hospital.service.impl.*;
import com.hospital.util.DateUtils;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Map;

public class SystemIntegrationTest {

    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("  SMART HOSPITAL SYSTEM - COMPREHENSIVE AUTOMATED INTEGRATION TEST SUITE");
        System.out.println("============================================================================");

        runTest("TC-01: Password Hashing Integrity", SystemIntegrationTest::testPasswordHashing);
        runTest("TC-02: Patient Registration & Session Token", SystemIntegrationTest::testPatientRegistration);
        runTest("TC-03: Doctor Search & Comparator Sorting", SystemIntegrationTest::testDoctorSearchAndSorting);
        runTest("TC-04: Emergency Triage PriorityQueue Heap Ordering", SystemIntegrationTest::testEmergencyTriageHeapOrder);
        runTest("TC-05: Normal FIFO Queue Fairness", SystemIntegrationTest::testNormalFIFOQueue);
        runTest("TC-06: Double Booking Collision Prevention", SystemIntegrationTest::testDoubleBookingPrevention);
        runTest("TC-07: Medical Record & Diagnosis Completion", SystemIntegrationTest::testMedicalRecordCreation);
        runTest("TC-08: Billing Fee Math & Payment Settlement", SystemIntegrationTest::testBillingAndPayment);
        runTest("TC-09: SQL Injection Parameterization Defense", SystemIntegrationTest::testSQLInjectionDefense);
        runTest("TC-10: Patient Cache Manager O(1) Lookup", SystemIntegrationTest::testPatientCacheManager);

        System.out.println("----------------------------------------------------------------------------");
        System.out.println("  TEST SUMMARY RESULT: Passed = " + passedTests + " | Failed = " + failedTests + " | Total = " + (passedTests + failedTests));
        System.out.println("============================================================================");
        if (failedTests > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("  [PASS] " + name);
            passedTests++;
        } catch (Throwable e) {
            System.err.println("  [FAIL] " + name + " -> " + e.getMessage());
            e.printStackTrace(System.err);
            failedTests++;
        }
    }

    private static void testPasswordHashing() {
        String raw = "SecurePass@2026";
        String hash1 = PasswordHasher.hashPassword(raw);
        String hash2 = PasswordHasher.hashPassword(raw);

        assertTrue("Hash mismatch", hash1.equals(hash2));
        assertTrue("Verification failed", PasswordHasher.verifyPassword(raw, hash1));
        assertFalse("Wrong password verified", PasswordHasher.verifyPassword("WrongPass", hash1));
    }

    private static void testPatientRegistration() {
        AuthService authService = new AuthServiceImpl();
        String email = "test.patient." + System.currentTimeMillis() + "@gmail.com";
        String phone = "99" + (10000000 + new java.util.Random().nextInt(89999999));

        Map<String, Object> res = authService.registerPatient(email, "Password@123", "Test", "Patient", phone, "1995-05-15", "MALE", "O+", "123 Test St");
        assertTrue("Token missing", res.containsKey("token"));
        assertTrue("User missing", res.containsKey("user"));
    }

    private static void testDoctorSearchAndSorting() {
        DoctorService docService = new DoctorServiceImpl();
        List<Doctor> docs = docService.searchDoctors(null, null, null, null, "fee_asc");
        if (docs.size() >= 2) {
            assertTrue("Fee ascending sort failed", docs.get(0).getConsultationFee().compareTo(docs.get(1).getConsultationFee()) <= 0);
        }
    }

    private static void testEmergencyTriageHeapOrder() {
        EmergencyTriageQueue heap = new EmergencyTriageQueue();

        Appointment norm = new Appointment(1L, "APT-NORM", 1L, 1L, DateUtils.getCurrentDate(), DateUtils.getCurrentTime(), "NORMAL", "SCHEDULED", "Checkup");
        Appointment emerg = new Appointment(2L, "APT-EMERG", 2L, 1L, DateUtils.getCurrentDate(), DateUtils.getCurrentTime(), "EMERGENCY", "SCHEDULED", "Accident");
        Appointment crit = new Appointment(3L, "APT-CRIT", 3L, 1L, DateUtils.getCurrentDate(), DateUtils.getCurrentTime(), "CRITICAL", "SCHEDULED", "Cardiac Arrest");

        heap.enqueueEmergency(norm);
        heap.enqueueEmergency(emerg);
        heap.enqueueEmergency(crit);

        Appointment first = heap.pollNextPatient();
        Appointment second = heap.pollNextPatient();
        Appointment third = heap.pollNextPatient();

        assertTrue("First polled should be CRITICAL", "CRITICAL".equalsIgnoreCase(first.getPriorityLevel()));
        assertTrue("Second polled should be EMERGENCY", "EMERGENCY".equalsIgnoreCase(second.getPriorityLevel()));
        assertTrue("Third polled should be NORMAL", "NORMAL".equalsIgnoreCase(third.getPriorityLevel()));
    }

    private static void testNormalFIFOQueue() {
        NormalAppointmentQueue fifo = new NormalAppointmentQueue();

        Appointment app1 = new Appointment(1L, "APT-1", 1L, 1L, DateUtils.getCurrentDate(), DateUtils.getCurrentTime(), "NORMAL", "SCHEDULED", "Reason 1");
        Appointment app2 = new Appointment(2L, "APT-2", 2L, 1L, DateUtils.getCurrentDate(), DateUtils.getCurrentTime(), "NORMAL", "SCHEDULED", "Reason 2");

        fifo.enqueue(app1);
        fifo.enqueue(app2);

        assertTrue("FIFO 1st item mismatch", fifo.dequeue().getAppointmentNumber().equals("APT-1"));
        assertTrue("FIFO 2nd item mismatch", fifo.dequeue().getAppointmentNumber().equals("APT-2"));
    }

    private static void testDoubleBookingPrevention() {
        // Create test doctor & patient
        UserDAO userDAO = new UserDAOImpl();
        DoctorDAO docDAO = new DoctorDAOImpl();
        DepartmentDAO deptDAO = new DepartmentDAOImpl();
        PatientDAO patientDAO = new PatientDAOImpl();

        Department dept = deptDAO.findAll().stream().findFirst().orElseGet(() -> deptDAO.create(new Department(null, "TEST", "Test Dept", "Desc")));
        User uDoc = userDAO.create(new User(null, "doc.test." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "DOCTOR", true));
        Doctor doc = docDAO.create(new Doctor(null, uDoc.getId(), dept.getId(), "Test", "Doc", "LIC-" + System.currentTimeMillis(), "Cardiology", 10, new BigDecimal("500.00")));

        User uPat = userDAO.create(new User(null, "pat.test." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "PATIENT", true));
        Patient pat1 = patientDAO.create(new Patient(null, uPat.getId(), "Pat1", "Test", "98" + (10000000 + new java.util.Random().nextInt(89999999)), Date.valueOf("1990-01-01"), "MALE", "O+", "Address"));

        AppointmentService apptService = new AppointmentServiceImpl();
        Date date = DateUtils.getCurrentDate();
        Time time = Time.valueOf("14:30:00");

        try {
            // First booking
            apptService.bookAppointment(pat1.getId(), doc.getId(), date, time, "NORMAL", "First Booking");
            // Second booking at exact same slot MUST throw SlotUnavailableException
            apptService.bookAppointment(pat1.getId(), doc.getId(), date, time, "NORMAL", "Second Booking Collision");
            assertTrue("Double booking should have failed!", false);
        } catch (SlotUnavailableException | TransactionException e) {
            assertTrue("Double booking caught", true);
        }
    }

    private static void testMedicalRecordCreation() {
        MedicalRecordService medService = new MedicalRecordServiceImpl();
        // Create dummy appointment for test
        AppointmentService apptService = new AppointmentServiceImpl();
        UserDAO userDAO = new UserDAOImpl();
        DoctorDAO docDAO = new DoctorDAOImpl();
        DepartmentDAO deptDAO = new DepartmentDAOImpl();
        PatientDAO patientDAO = new PatientDAOImpl();

        Department dept = deptDAO.findAll().stream().findFirst().get();
        User uDoc = userDAO.create(new User(null, "doc.med." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "DOCTOR", true));
        Doctor doc = docDAO.create(new Doctor(null, uDoc.getId(), dept.getId(), "Med", "Doc", "LIC-MED-" + System.currentTimeMillis(), "Cardiology", 10, new BigDecimal("500.00")));
        User uPat = userDAO.create(new User(null, "pat.med." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "PATIENT", true));
        Patient pat = patientDAO.create(new Patient(null, uPat.getId(), "PatMed", "Test", "97" + (10000000 + new java.util.Random().nextInt(89999999)), Date.valueOf("1990-01-01"), "MALE", "O+", "Address"));

        Appointment appt = apptService.bookAppointment(pat.getId(), doc.getId(), DateUtils.getCurrentDate(), Time.valueOf("16:00:00"), "NORMAL", "Med Record Test");

        MedicalRecord mr = medService.createMedicalRecord(appt.getId(), pat.getId(), doc.getId(), "Acute Bronchitis", "Fever and severe cough", "Antibiotics and rest", "Followup in 7 days");
        assertTrue("Record creation failed", mr.getId() != null);
    }

    private static void testBillingAndPayment() {
        BillingService billingService = new BillingServiceImpl();
        AppointmentService apptService = new AppointmentServiceImpl();
        UserDAO userDAO = new UserDAOImpl();
        DoctorDAO docDAO = new DoctorDAOImpl();
        DepartmentDAO deptDAO = new DepartmentDAOImpl();
        PatientDAO patientDAO = new PatientDAOImpl();

        Department dept = deptDAO.findAll().stream().findFirst().get();
        User uDoc = userDAO.create(new User(null, "doc.bill." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "DOCTOR", true));
        Doctor doc = docDAO.create(new Doctor(null, uDoc.getId(), dept.getId(), "Bill", "Doc", "LIC-BILL-" + System.currentTimeMillis(), "Cardiology", 10, new BigDecimal("800.00")));
        User uPat = userDAO.create(new User(null, "pat.bill." + System.currentTimeMillis() + "@hosp.com", PasswordHasher.hashPassword("Pass123"), "PATIENT", true));
        Patient pat = patientDAO.create(new Patient(null, uPat.getId(), "PatBill", "Test", "96" + (10000000 + new java.util.Random().nextInt(89999999)), Date.valueOf("1990-01-01"), "MALE", "O+", "Address"));

        Appointment appt = apptService.bookAppointment(pat.getId(), doc.getId(), DateUtils.getCurrentDate(), Time.valueOf("17:00:00"), "NORMAL", "Bill Test");
        Bill bill = billingService.getBillByAppointmentId(appt.getId());

        Bill updatedBill = billingService.updateBillFees(bill.getId(), new BigDecimal("800.00"), new BigDecimal("350.00"), new BigDecimal("500.00"), new BigDecimal("50.00"));
        BigDecimal expectedTotal = new BigDecimal("1700.00");
        assertTrue("Total fee math mismatch", updatedBill.getTotalAmount().compareTo(expectedTotal) == 0);

        Payment payment = billingService.processPayment(bill.getId(), expectedTotal, "UPI");
        assertTrue("Payment reference null", payment.getTransactionReference() != null);
    }

    private static void testSQLInjectionDefense() {
        PatientDAO patientDAO = new PatientDAOImpl();
        String injectionAttempt = "'; DROP TABLE users; --";
        var opt = patientDAO.findByPhone(injectionAttempt);
        assertTrue("SQL Injection safely handled", opt.isEmpty());
    }

    private static void testPatientCacheManager() {
        PatientCacheManager cache = new PatientCacheManager();
        Patient p = new Patient(100L, 100L, "John", "CacheTest", "9998887776", Date.valueOf("1990-01-01"), "MALE", "O+", "Address");

        cache.cachePatient(p, "cachetest@hospital.com");
        assertTrue("Cache ID lookup failed", cache.getPatientById(100L) != null);
        assertTrue("Cache Phone lookup failed", cache.getPatientByPhone("9998887776") != null);
        assertTrue("Cache Email registered failed", cache.isEmailRegistered("cachetest@hospital.com"));
    }

    private static void assertTrue(String message, boolean condition) {
        if (!condition) throw new RuntimeException("Assertion Failed: " + message);
    }

    private static void assertFalse(String message, boolean condition) {
        if (condition) throw new RuntimeException("Assertion Failed: " + message);
    }
}
