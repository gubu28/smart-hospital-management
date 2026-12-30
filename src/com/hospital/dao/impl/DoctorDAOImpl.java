package com.hospital.dao.impl;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorDAOImpl implements DoctorDAO {

    @Override
    public Doctor create(Doctor doctor) {
        String sql = "INSERT INTO doctors (user_id, department_id, first_name, last_name, license_number, specialization, experience_years, consultation_fee) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, doctor.getUserId());
            stmt.setLong(2, doctor.getDepartmentId());
            stmt.setString(3, doctor.getFirstName());
            stmt.setString(4, doctor.getLastName());
            stmt.setString(5, doctor.getLicenseNumber());
            stmt.setString(6, doctor.getSpecialization());
            stmt.setInt(7, doctor.getExperienceYears() != null ? doctor.getExperienceYears() : 0);
            stmt.setBigDecimal(8, doctor.getConsultationFee());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        doctor.setId(rs.getLong(1));
                    }
                }
            }
            return doctor;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Doctor> findById(Long id) {
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id WHERE d.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDoctor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding doctor by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Doctor> findByUserId(Long userId) {
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id WHERE d.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDoctor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding doctor by user_id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Doctor> findByLicenseNumber(String licenseNumber) {
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id WHERE d.license_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, licenseNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDoctor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding doctor by license_number: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Doctor> findAll() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id ORDER BY d.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToDoctor(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing doctors: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Doctor> findByDepartmentId(Long departmentId) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id WHERE d.department_id = ? ORDER BY d.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, departmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDoctor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering doctors by department: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Doctor> findBySpecialization(String specialization) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT d.*, dept.name AS dept_name, u.email FROM doctors d JOIN departments dept ON d.department_id = dept.id JOIN users u ON d.user_id = u.id WHERE LOWER(d.specialization) LIKE ? ORDER BY d.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + specialization.toLowerCase() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDoctor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering doctors by specialization: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Doctor doctor) {
        String sql = "UPDATE doctors SET department_id = ?, first_name = ?, last_name = ?, license_number = ?, specialization = ?, experience_years = ?, consultation_fee = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, doctor.getDepartmentId());
            stmt.setString(2, doctor.getFirstName());
            stmt.setString(3, doctor.getLastName());
            stmt.setString(4, doctor.getLicenseNumber());
            stmt.setString(5, doctor.getSpecialization());
            stmt.setInt(6, doctor.getExperienceYears());
            stmt.setBigDecimal(7, doctor.getConsultationFee());
            stmt.setLong(8, doctor.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating doctor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM doctors WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting doctor: " + e.getMessage(), e);
        }
    }

    private Doctor mapResultSetToDoctor(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getLong("id"));
        d.setUserId(rs.getLong("user_id"));
        d.setDepartmentId(rs.getLong("department_id"));
        d.setFirstName(rs.getString("first_name"));
        d.setLastName(rs.getString("last_name"));
        d.setLicenseNumber(rs.getString("license_number"));
        d.setSpecialization(rs.getString("specialization"));
        d.setExperienceYears(rs.getInt("experience_years"));
        d.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        d.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            d.setDepartmentName(rs.getString("dept_name"));
            d.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {}
        return d;
    }
}
