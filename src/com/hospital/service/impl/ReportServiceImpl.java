package com.hospital.service.impl;

import com.hospital.dao.*;
import com.hospital.dao.impl.*;
import com.hospital.model.AuditLog;
import com.hospital.service.ReportService;
import com.hospital.util.DBConnection;
import com.hospital.util.DateUtils;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class ReportServiceImpl implements ReportService {

    private final PatientDAO patientDAO;
    private final DoctorDAO doctorDAO;
    private final AppointmentDAO appointmentDAO;
    private final BillingDAO billingDAO;
    private final AuditLogDAO auditLogDAO;

    public ReportServiceImpl() {
        this.patientDAO = new PatientDAOImpl();
        this.doctorDAO = new DoctorDAOImpl();
        this.appointmentDAO = new AppointmentDAOImpl();
        this.billingDAO = new BillingDAOImpl();
        this.auditLogDAO = new AuditLogDAOImpl();
    }

    @Override
    public Map<String, Object> getAdminDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalPatients", patientDAO.findAll().size());
        metrics.put("totalDoctors", doctorDAO.findAll().size());

        List<com.hospital.model.Appointment> todayApps = appointmentDAO.findByDateAndStatus(DateUtils.getCurrentDate(), "SCHEDULED");
        metrics.put("todayAppointmentsCount", todayApps.size());

        long emergencyCount = todayApps.stream().filter(a -> !"NORMAL".equalsIgnoreCase(a.getPriorityLevel())).count();
        metrics.put("emergencyCasesCount", emergencyCount);

        BigDecimal totalRev = BigDecimal.ZERO;
        for (var bill : billingDAO.findAll()) {
            if ("PAID".equalsIgnoreCase(bill.getPaymentStatus()) && bill.getTotalAmount() != null) {
                totalRev = totalRev.add(bill.getTotalAmount());
            }
        }
        metrics.put("totalRevenue", totalRev);
        return metrics;
    }

    @Override
    public List<Map<String, Object>> getDoctorPerformanceReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT d.id AS doctor_id, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name, dept.name AS dept_name, COUNT(a.id) AS total_app, SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_app, COALESCE(SUM(b.total_amount), 0.00) AS revenue FROM doctors d JOIN departments dept ON d.department_id = dept.id LEFT JOIN appointments a ON d.id = a.doctor_id LEFT JOIN bills b ON a.id = b.appointment_id AND b.payment_status = 'PAID' GROUP BY d.id, d.first_name, d.last_name, dept.name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("doctorId", rs.getLong("doctor_id"));
                row.put("doctorName", rs.getString("doctor_name"));
                row.put("departmentName", rs.getString("dept_name"));
                row.put("totalAppointments", rs.getInt("total_app"));
                row.put("completedAppointments", rs.getInt("completed_app"));
                row.put("revenue", rs.getBigDecimal("revenue"));
                list.add(row);
            }
        } catch (Exception e) {
            // Log fallback
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> getDepartmentRevenueReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT dept.id AS dept_id, dept.name AS dept_name, COUNT(DISTINCT d.id) AS doc_count, COUNT(a.id) AS app_count, COALESCE(SUM(b.total_amount), 0.00) AS total_rev FROM departments dept LEFT JOIN doctors d ON dept.id = d.department_id LEFT JOIN appointments a ON d.id = a.doctor_id LEFT JOIN bills b ON a.id = b.appointment_id AND b.payment_status = 'PAID' GROUP BY dept.id, dept.name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("departmentId", rs.getLong("dept_id"));
                row.put("departmentName", rs.getString("dept_name"));
                row.put("doctorCount", rs.getInt("doc_count"));
                row.put("appointmentCount", rs.getInt("app_count"));
                row.put("totalRevenue", rs.getBigDecimal("total_rev"));
                list.add(row);
            }
        } catch (Exception e) {
            // Log fallback
        }
        return list;
    }

    @Override
    public List<AuditLog> getRecentAuditLogs(int limit) {
        return auditLogDAO.findRecent(limit > 0 ? limit : 50);
    }
}
