package com.hospital.dao.impl;

import com.hospital.dao.DoctorAvailabilityDAO;
import com.hospital.model.DoctorAvailability;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorAvailabilityDAOImpl implements DoctorAvailabilityDAO {

    @Override
    public DoctorAvailability create(DoctorAvailability availability) {
        String sql = "INSERT INTO doctor_availability (doctor_id, available_date, start_time, end_time, max_patients, is_booked) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, availability.getDoctorId());
            stmt.setDate(2, availability.getAvailableDate());
            stmt.setTime(3, availability.getStartTime());
            stmt.setTime(4, availability.getEndTime());
            stmt.setInt(5, availability.getMaxPatients() != null ? availability.getMaxPatients() : 10);
            stmt.setBoolean(6, availability.getIsBooked() != null ? availability.getIsBooked() : false);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        availability.setId(rs.getLong(1));
                    }
                }
            }
            return availability;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating doctor availability slot: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<DoctorAvailability> findById(Long id) {
        String sql = "SELECT da.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM doctor_availability da JOIN doctors d ON da.doctor_id = d.id WHERE da.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAvailability(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding availability slot by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<DoctorAvailability> findByDoctorId(Long doctorId) {
        List<DoctorAvailability> list = new ArrayList<>();
        String sql = "SELECT da.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM doctor_availability da JOIN doctors d ON da.doctor_id = d.id WHERE da.doctor_id = ? ORDER BY da.available_date ASC, da.start_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAvailability(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding availability for doctor: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<DoctorAvailability> findByDoctorAndDate(Long doctorId, Date date) {
        List<DoctorAvailability> list = new ArrayList<>();
        String sql = "SELECT da.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM doctor_availability da JOIN doctors d ON da.doctor_id = d.id WHERE da.doctor_id = ? AND da.available_date = ? ORDER BY da.start_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            stmt.setDate(2, date);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAvailability(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding availability by doctor and date: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<DoctorAvailability> findSpecificSlot(Long doctorId, Date date, Time startTime) {
        String sql = "SELECT da.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doc_name FROM doctor_availability da JOIN doctors d ON da.doctor_id = d.id WHERE da.doctor_id = ? AND da.available_date = ? AND da.start_time = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctorId);
            stmt.setDate(2, date);
            stmt.setTime(3, startTime);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAvailability(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking specific slot availability: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean update(DoctorAvailability availability) {
        String sql = "UPDATE doctor_availability SET available_date = ?, start_time = ?, end_time = ?, max_patients = ?, is_booked = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, availability.getAvailableDate());
            stmt.setTime(2, availability.getStartTime());
            stmt.setTime(3, availability.getEndTime());
            stmt.setInt(4, availability.getMaxPatients());
            stmt.setBoolean(5, availability.getIsBooked());
            stmt.setLong(6, availability.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating doctor availability: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM doctor_availability WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting doctor availability: " + e.getMessage(), e);
        }
    }

    private DoctorAvailability mapResultSetToAvailability(ResultSet rs) throws SQLException {
        DoctorAvailability da = new DoctorAvailability();
        da.setId(rs.getLong("id"));
        da.setDoctorId(rs.getLong("doctor_id"));
        da.setAvailableDate(rs.getDate("available_date"));
        da.setStartTime(rs.getTime("start_time"));
        da.setEndTime(rs.getTime("end_time"));
        da.setMaxPatients(rs.getInt("max_patients"));
        da.setIsBooked(rs.getBoolean("is_booked"));
        da.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            da.setDoctorName(rs.getString("doc_name"));
        } catch (SQLException ignored) {}
        return da;
    }
}
