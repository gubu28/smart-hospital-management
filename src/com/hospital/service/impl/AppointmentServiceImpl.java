package com.hospital.service.impl;

import com.hospital.dao.*;
import com.hospital.dao.impl.*;
import com.hospital.dsa.EmergencyTriageQueue;
import com.hospital.dsa.NormalAppointmentQueue;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.exception.SlotUnavailableException;
import com.hospital.exception.TransactionException;
import com.hospital.model.*;
import com.hospital.service.AppointmentService;
import com.hospital.util.DBConnection;
import com.hospital.util.DateUtils;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.*;

public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentDAO appointmentDAO;
    private final DoctorDAO doctorDAO;
    private final PatientDAO patientDAO;
    private final BillingDAO billingDAO;
    private final AuditLogDAO auditLogDAO;

    // DSA In-Memory Queues
    private final EmergencyTriageQueue emergencyQueue;
    private final NormalAppointmentQueue normalQueue;

    public AppointmentServiceImpl() {
        this.appointmentDAO = new AppointmentDAOImpl();
        this.doctorDAO = new DoctorDAOImpl();
        this.patientDAO = new PatientDAOImpl();
        this.billingDAO = new BillingDAOImpl();
        this.auditLogDAO = new AuditLogDAOImpl();
        this.emergencyQueue = new EmergencyTriageQueue();
        this.normalQueue = new NormalAppointmentQueue();

        loadActiveQueuesFromDB();
    }

    private void loadActiveQueuesFromDB() {
        try {
            List<Appointment> todayApps = appointmentDAO.findByDateAndStatus(DateUtils.getCurrentDate(), "SCHEDULED");
            for (Appointment app : todayApps) {
                if ("NORMAL".equalsIgnoreCase(app.getPriorityLevel())) {
                    normalQueue.enqueue(app);
                } else {
                    emergencyQueue.enqueueEmergency(app);
                }
            }
        } catch (Exception ignored) {}
    }

    @Override
    public Appointment bookAppointment(Long patientId, Long doctorId, Date date, Time time, String priorityLevel, String reason) {
        // 1. Validate Input & Entities
        Patient patient = patientDAO.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient ID " + patientId + " not found."));
        Doctor doctor = doctorDAO.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor ID " + doctorId + " not found."));

        if (!DateUtils.isFutureOrToday(date)) {
            throw new RuntimeException("Appointment date must be today or in the future.");
        }

        // 2. Double Booking & Collision Check
        if (appointmentDAO.checkSlotCollision(doctorId, date, time)) {
            throw new SlotUnavailableException("Doctor " + doctor.getFullName() + " is already booked for " + date + " at " + time);
        }

        String priority = (priorityLevel != null && !priorityLevel.trim().isEmpty()) ? priorityLevel.toUpperCase() : "NORMAL";
        String appointmentNumber = generateAppointmentNumber();

        Appointment app = new Appointment();
        app.setAppointmentNumber(appointmentNumber);
        app.setPatientId(patientId);
        app.setDoctorId(doctorId);
        app.setAppointmentDate(date);
        app.setAppointmentTime(time);
        app.setPriorityLevel(priority);
        app.setStatus("SCHEDULED");
        app.setReason(reason);

        // 3. Database Transaction (Atomic Appointment + Bill Creation)
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID Transaction

            // Step A: Save Appointment
            Appointment createdApp = appointmentDAO.create(app);

            // Step B: Create Initial Billing Record
            Bill bill = new Bill();
            bill.setAppointmentId(createdApp.getId());
            bill.setPatientId(patientId);
            bill.setConsultationFee(doctor.getConsultationFee() != null ? doctor.getConsultationFee() : BigDecimal.ZERO);
            bill.setMedicineFee(BigDecimal.ZERO);
            bill.setTestFee(BigDecimal.ZERO);
            bill.setOtherCharges(BigDecimal.ZERO);
            bill.setPaymentStatus("PENDING");
            billingDAO.create(bill);

            // Step C: Log Audit Event
            auditLogDAO.logAction(patient.getUserId(), "BOOK_APPOINTMENT", "appointments", createdApp.getId(), "127.0.0.1");

            conn.commit(); // Commit Transaction

            // 4. Add to Appropriate DSA Queue
            if ("NORMAL".equalsIgnoreCase(priority)) {
                normalQueue.enqueue(createdApp);
            } else {
                emergencyQueue.enqueueEmergency(createdApp);
            }

            return createdApp;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on failure
                } catch (Exception rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            throw new TransactionException("Failed to book appointment due to transaction error: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment ID " + id + " not found."));
    }

    @Override
    public Appointment getAppointmentByNumber(String number) {
        return appointmentDAO.findByAppointmentNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment number " + number + " not found."));
    }

    @Override
    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentDAO.findByPatientId(patientId);
    }

    @Override
    public List<Appointment> getDoctorAppointments(Long doctorId, Date date) {
        if (date != null) {
            return appointmentDAO.findByDoctorAndDate(doctorId, date);
        }
        return appointmentDAO.findByDoctorId(doctorId);
    }

    @Override
    public List<Appointment> getTodayAppointments() {
        return appointmentDAO.findByDateAndStatus(DateUtils.getCurrentDate(), "SCHEDULED");
    }

    @Override
    public Map<String, Object> processNextInQueue() {
        Map<String, Object> result = new HashMap<>();
        Appointment nextApp = null;

        // Emergency PriorityQueue is always serviced before Normal Queue
        if (!emergencyQueue.isEmpty()) {
            nextApp = emergencyQueue.pollNextPatient();
            result.put("queueType", "EMERGENCY_TRIAGE_HEAP");
        } else if (!normalQueue.isEmpty()) {
            nextApp = normalQueue.dequeue();
            result.put("queueType", "NORMAL_FIFO_LINKEDLIST");
        }

        if (nextApp != null) {
            appointmentDAO.updateStatus(nextApp.getId(), "IN_PROGRESS");
            nextApp.setStatus("IN_PROGRESS");
            result.put("appointment", nextApp);
            result.put("message", "Patient called for consultation.");
        } else {
            result.put("message", "No active patients in queue.");
        }
        return result;
    }

    @Override
    public boolean cancelAppointment(Long appointmentId, Long patientId) {
        Appointment app = getAppointmentById(appointmentId);
        if (!app.getPatientId().equals(patientId)) {
            throw new RuntimeException("Unauthorized: Cannot cancel another patient's appointment.");
        }
        if ("COMPLETED".equalsIgnoreCase(app.getStatus())) {
            throw new RuntimeException("Cannot cancel a completed appointment.");
        }
        boolean updated = appointmentDAO.updateStatus(appointmentId, "CANCELLED");
        if (updated) {
            auditLogDAO.logAction(null, "CANCEL_APPOINTMENT", "appointments", appointmentId, "127.0.0.1");
        }
        return updated;
    }

    @Override
    public boolean updateStatus(Long appointmentId, String newStatus) {
        getAppointmentById(appointmentId);
        return appointmentDAO.updateStatus(appointmentId, newStatus);
    }

    @Override
    public List<Appointment> getQueuedEmergencyAppointments() {
        return emergencyQueue.getAllQueuedPatients();
    }

    @Override
    public List<Appointment> getQueuedNormalAppointments() {
        return normalQueue.getQueueSnapshot();
    }

    private String generateAppointmentNumber() {
        String datePrefix = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        int randomNum = new Random().nextInt(9000) + 1000;
        return "APT-" + datePrefix + "-" + randomNum;
    }
}
