package com.hospital.dao;

import com.hospital.model.Doctor;
import java.util.List;
import java.util.Optional;

public interface DoctorDAO {
    Doctor create(Doctor doctor);
    Optional<Doctor> findById(Long id);
    Optional<Doctor> findByUserId(Long userId);
    Optional<Doctor> findByLicenseNumber(String licenseNumber);
    List<Doctor> findAll();
    List<Doctor> findByDepartmentId(Long departmentId);
    List<Doctor> findBySpecialization(String specialization);
    boolean update(Doctor doctor);
    boolean delete(Long id);
}
