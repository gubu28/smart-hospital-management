package com.hospital.dao.impl;

import com.hospital.dao.BillingDAO;
import com.hospital.model.Bill;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BillingDAOImpl implements BillingDAO {

    @Override
    public Bill create(Bill bill) {
        bill.calculateTotal();
        String sql = "INSERT INTO bills (appointment_id, patient_id, consultation_fee, medicine_fee, test_fee, other_charges, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, bill.getAppointmentId());
            stmt.setLong(2, bill.getPatientId());
            stmt.setBigDecimal(3, bill.getConsultationFee());
            stmt.setBigDecimal(4, bill.getMedicineFee());
            stmt.setBigDecimal(5, bill.getTestFee());
            stmt.setBigDecimal(6, bill.getOtherCharges());
            stmt.setBigDecimal(7, bill.getTotalAmount());
            stmt.setString(8, bill.getPaymentStatus() != null ? bill.getPaymentStatus() : "PENDING");

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        bill.setId(rs.getLong(1));
                    }
                }
            }
            return bill;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating bill: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Bill> findById(Long id) {
        String sql = "SELECT b.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, a.appointment_number FROM bills b JOIN patients p ON b.patient_id = p.id JOIN appointments a ON b.appointment_id = a.id WHERE b.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBill(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding bill by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Bill> findByAppointmentId(Long appointmentId) {
        String sql = "SELECT b.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, a.appointment_number FROM bills b JOIN patients p ON b.patient_id = p.id JOIN appointments a ON b.appointment_id = a.id WHERE b.appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, appointmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBill(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding bill by appointment_id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Bill> findByPatientId(Long patientId) {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, a.appointment_number FROM bills b JOIN patients p ON b.patient_id = p.id JOIN appointments a ON b.appointment_id = a.id WHERE b.patient_id = ? ORDER BY b.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToBill(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding bills by patient: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Bill> findAll() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name, ' ', p.last_name) AS patient_name, a.appointment_number FROM bills b JOIN patients p ON b.patient_id = p.id JOIN appointments a ON b.appointment_id = a.id ORDER BY b.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToBill(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing bills: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(Long billId, String status) {
        String sql = "UPDATE bills SET payment_status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setLong(2, billId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating bill status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Bill bill) {
        bill.calculateTotal();
        String sql = "UPDATE bills SET consultation_fee = ?, medicine_fee = ?, test_fee = ?, other_charges = ?, total_amount = ?, payment_status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, bill.getConsultationFee());
            stmt.setBigDecimal(2, bill.getMedicineFee());
            stmt.setBigDecimal(3, bill.getTestFee());
            stmt.setBigDecimal(4, bill.getOtherCharges());
            stmt.setBigDecimal(5, bill.getTotalAmount());
            stmt.setString(6, bill.getPaymentStatus());
            stmt.setLong(7, bill.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating bill: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM bills WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting bill: " + e.getMessage(), e);
        }
    }

    private Bill mapResultSetToBill(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setId(rs.getLong("id"));
        b.setAppointmentId(rs.getLong("appointment_id"));
        b.setPatientId(rs.getLong("patient_id"));
        b.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        b.setMedicineFee(rs.getBigDecimal("medicine_fee"));
        b.setTestFee(rs.getBigDecimal("test_fee"));
        b.setOtherCharges(rs.getBigDecimal("other_charges"));
        b.setTotalAmount(rs.getBigDecimal("total_amount"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            b.setPatientName(rs.getString("patient_name"));
            b.setAppointmentNumber(rs.getString("appointment_number"));
        } catch (SQLException ignored) {}
        return b;
    }
}
