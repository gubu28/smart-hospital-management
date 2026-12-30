package com.hospital.dao.impl;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentDAOImpl implements AppointmentDAO {

    @Override
    public Appointment create(Appointment appointment) {
        String sql = "INSERT INTO appointments (appointment_number, patient_id, doctor_id, appointment_date, appointment_time, priority_level, status, reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, appointment.getAppointmentNumber());
            stmt.setLong(2, appointment.getPatientId());
            stmt.setLong(3, appointment.getDoctorId());
            stmt.setDate(4, appointment.getAppointmentDate());
            stmt.setTime(5, appointment.getAppointmentTime());
            stmt.setString(6, appointment.getPriorityLevel() != null ? appointment.getPriorityLevel() : "NORMAL");
            stmt.setString(7, appointment.getStatus() != null ? appointment.getStatus() : "SCHEDULED");
            stmt.setString(8, appointment.getReason());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        appointment.setId(rs.getLong(1));
                    }
                }
            }
            return appointment;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating appointment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointment by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Appointment> findByAppointmentNumber(String number) {
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.appointment_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, number);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointment by number: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Appointment> findByPatientId(Long patientId) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.patient_id = ? ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointments by patient: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Appointment> findByDoctorId(Long doctorId) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC, a.appointment_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointments by doctor: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Appointment> findByDoctorAndDate(Long doctorId, Date date) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.doctor_id = ? AND a.appointment_date = ? ORDER BY a.appointment_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            stmt.setDate(2, date);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding doctor appointments by date: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Appointment> findByDateAndStatus(Date date, String status) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id WHERE a.appointment_date = ? AND a.status = ? ORDER BY a.appointment_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, date);
            stmt.setString(2, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointments by date and status: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Appointment> findAll() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, p.phone AS patient_phone, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, dept.name AS dept_name FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id JOIN departments dept ON d.department_id = dept.id ORDER BY a.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToAppointment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing all appointments: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(Long id, String status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setLong(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating appointment status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean checkSlotCollision(Long doctorId, Date date, Time time) {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ? AND status != 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            stmt.setDate(2, date);
            stmt.setTime(3, time);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking appointment slot collision: " + e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean update(Appointment appointment) {
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, appointment_time = ?, priority_level = ?, status = ?, reason = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, appointment.getPatientId());
            stmt.setLong(2, appointment.getDoctorId());
            stmt.setDate(3, appointment.getAppointmentDate());
            stmt.setTime(4, appointment.getAppointmentTime());
            stmt.setString(5, appointment.getPriorityLevel());
            stmt.setString(6, appointment.getStatus());
            stmt.setString(7, appointment.getReason());
            stmt.setLong(8, appointment.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating appointment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting appointment: " + e.getMessage(), e);
        }
    }

    private Appointment mapResultSetToAppointment(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setAppointmentNumber(rs.getString("appointment_number"));
        a.setPatientId(rs.getLong("patient_id"));
        a.setDoctorId(rs.getLong("doctor_id"));
        a.setAppointmentDate(rs.getDate("appointment_date"));
        a.setAppointmentTime(rs.getTime("appointment_time"));
        a.setPriorityLevel(rs.getString("priority_level"));
        a.setStatus(rs.getString("status"));
        a.setReason(rs.getString("reason"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            a.setPatientName(rs.getString("patient_name"));
            a.setPatientPhone(rs.getString("patient_phone"));
            a.setDoctorName(rs.getString("doc_name"));
            a.setDepartmentName(rs.getString("dept_name"));
        } catch (SQLException ignored) {}
        return a;
    }
}
