package com.hospital.dao.impl;

import com.hospital.dao.MedicalRecordDAO;
import com.hospital.model.MedicalRecord;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicalRecordDAOImpl implements MedicalRecordDAO {

    @Override
    public MedicalRecord create(MedicalRecord record) {
        String sql = "INSERT INTO medical_records (appointment_id, patient_id, doctor_id, diagnosis, symptoms, treatment_plan, doctor_notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, record.getAppointmentId());
            stmt.setLong(2, record.getPatientId());
            stmt.setLong(3, record.getDoctorId());
            stmt.setString(4, record.getDiagnosis());
            stmt.setString(5, record.getSymptoms());
            stmt.setString(6, record.getTreatmentPlan());
            stmt.setString(7, record.getDoctorNotes());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        record.setId(rs.getLong(1));
                    }
                }
            }
            return record;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating medical record: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<MedicalRecord> findById(Long id) {
        String sql = "SELECT mr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, a.appointment_number FROM medical_records mr JOIN patients p ON mr.patient_id = p.id JOIN doctors d ON mr.doctor_id = d.id JOIN appointments a ON mr.appointment_id = a.id WHERE mr.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding medical record by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<MedicalRecord> findByAppointmentId(Long appointmentId) {
        String sql = "SELECT mr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, a.appointment_number FROM medical_records mr JOIN patients p ON mr.patient_id = p.id JOIN doctors d ON mr.doctor_id = d.id JOIN appointments a ON mr.appointment_id = a.id WHERE mr.appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, appointmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding medical record by appointment_id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<MedicalRecord> findByPatientId(Long patientId) {
        List<MedicalRecord> list = new ArrayList<>();
        String sql = "SELECT mr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, a.appointment_number FROM medical_records mr JOIN patients p ON mr.patient_id = p.id JOIN doctors d ON mr.doctor_id = d.id JOIN appointments a ON mr.appointment_id = a.id WHERE mr.patient_id = ? ORDER BY mr.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding medical records by patient: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<MedicalRecord> findByDoctorId(Long doctorId) {
        List<MedicalRecord> list = new ArrayList<>();
        String sql = "SELECT mr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name, a.appointment_number FROM medical_records mr JOIN patients p ON mr.patient_id = p.id JOIN doctors d ON mr.doctor_id = d.id JOIN appointments a ON mr.appointment_id = a.id WHERE mr.doctor_id = ? ORDER BY mr.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding medical records by doctor: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(MedicalRecord record) {
        String sql = "UPDATE medical_records SET diagnosis = ?, symptoms = ?, treatment_plan = ?, doctor_notes = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, record.getDiagnosis());
            stmt.setString(2, record.getSymptoms());
            stmt.setString(3, record.getTreatmentPlan());
            stmt.setString(4, record.getDoctorNotes());
            stmt.setLong(5, record.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating medical record: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM medical_records WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting medical record: " + e.getMessage(), e);
        }
    }

    private MedicalRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        MedicalRecord mr = new MedicalRecord();
        mr.setId(rs.getLong("id"));
        mr.setAppointmentId(rs.getLong("appointment_id"));
        mr.setPatientId(rs.getLong("patient_id"));
        mr.setDoctorId(rs.getLong("doctor_id"));
        mr.setDiagnosis(rs.getString("diagnosis"));
        mr.setSymptoms(rs.getString("symptoms"));
        mr.setTreatmentPlan(rs.getString("treatment_plan"));
        mr.setDoctorNotes(rs.getString("doctor_notes"));
        mr.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            mr.setPatientName(rs.getString("patient_name"));
            mr.setDoctorName(rs.getString("doc_name"));
            mr.setAppointmentNumber(rs.getString("appointment_number"));
        } catch (SQLException ignored) {}
        return mr;
    }
}
