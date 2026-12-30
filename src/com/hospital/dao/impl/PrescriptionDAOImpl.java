package com.hospital.dao.impl;

import com.hospital.dao.PrescriptionDAO;
import com.hospital.model.Prescription;
import com.hospital.model.PrescriptionItem;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrescriptionDAOImpl implements PrescriptionDAO {

    @Override
    public Prescription create(Prescription prescription) {
        String sql = "INSERT INTO prescriptions (medical_record_id, patient_id, doctor_id, issue_date, notes) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, prescription.getMedicalRecordId());
            stmt.setLong(2, prescription.getPatientId());
            stmt.setLong(3, prescription.getDoctorId());
            stmt.setDate(4, prescription.getIssueDate());
            stmt.setString(5, prescription.getNotes());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        prescription.setId(rs.getLong(1));
                    }
                }
            }
            // Save Prescription Items
            if (prescription.getItems() != null && !prescription.getItems().isEmpty()) {
                for (PrescriptionItem item : prescription.getItems()) {
                    item.setPrescriptionId(prescription.getId());
                    addPrescriptionItem(item);
                }
            }
            return prescription;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating prescription: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Prescription> findById(Long id) {
        String sql = "SELECT pr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM prescriptions pr JOIN patients p ON pr.patient_id = p.id JOIN doctors d ON pr.doctor_id = d.id WHERE pr.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Prescription p = mapResultSetToPrescription(rs);
                    p.setItems(findItemsByPrescriptionId(p.getId()));
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding prescription by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Prescription> findByMedicalRecordId(Long medicalRecordId) {
        String sql = "SELECT pr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM prescriptions pr JOIN patients p ON pr.patient_id = p.id JOIN doctors d ON pr.doctor_id = d.id WHERE pr.medical_record_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, medicalRecordId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Prescription p = mapResultSetToPrescription(rs);
                    p.setItems(findItemsByPrescriptionId(p.getId()));
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding prescription by medical_record_id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Prescription> findByPatientId(Long patientId) {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT pr.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM prescriptions pr JOIN patients p ON pr.patient_id = p.id JOIN doctors d ON pr.doctor_id = d.id WHERE pr.patient_id = ? ORDER BY pr.issue_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Prescription p = mapResultSetToPrescription(rs);
                    p.setItems(findItemsByPrescriptionId(p.getId()));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding prescriptions by patient: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<PrescriptionItem> findItemsByPrescriptionId(Long prescriptionId) {
        List<PrescriptionItem> items = new ArrayList<>();
        String sql = "SELECT * FROM prescription_items WHERE prescription_id = ? ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, prescriptionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PrescriptionItem item = new PrescriptionItem();
                    item.setId(rs.getLong("id"));
                    item.setPrescriptionId(rs.getLong("prescription_id"));
                    item.setMedicineName(rs.getString("medicine_name"));
                    item.setDosage(rs.getString("dosage"));
                    item.setFrequency(rs.getString("frequency"));
                    item.setDurationDays(rs.getInt("duration_days"));
                    item.setCreatedAt(rs.getTimestamp("created_at"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching prescription items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public boolean addPrescriptionItem(PrescriptionItem item) {
        String sql = "INSERT INTO prescription_items (prescription_id, medicine_name, dosage, frequency, duration_days) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, item.getPrescriptionId());
            stmt.setString(2, item.getMedicineName());
            stmt.setString(3, item.getDosage());
            stmt.setString(4, item.getFrequency());
            stmt.setInt(5, item.getDurationDays() != null ? item.getDurationDays() : 1);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        item.setId(rs.getLong(1));
                    }
                }
            }
            return rows > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error adding prescription item: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM prescriptions WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting prescription: " + e.getMessage(), e);
        }
    }

    private Prescription mapResultSetToPrescription(ResultSet rs) throws SQLException {
        Prescription p = new Prescription();
        p.setId(rs.getLong("id"));
        p.setMedicalRecordId(rs.getLong("medical_record_id"));
        p.setPatientId(rs.getLong("patient_id"));
        p.setDoctorId(rs.getLong("doctor_id"));
        p.setIssueDate(rs.getDate("issue_date"));
        p.setNotes(rs.getString("notes"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            p.setPatientName(rs.getString("patient_name"));
            p.setDoctorName(rs.getString("doc_name"));
        } catch (SQLException ignored) {}
        return p;
    }
}
