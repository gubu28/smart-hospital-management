package com.hospital.dao;

import com.hospital.model.Patient;
import java.util.List;
import java.util.Optional;

public interface PatientDAO {
    Patient create(Patient patient);
    Optional<Patient> findById(Long id);
    Optional<Patient> findByUserId(Long userId);
    Optional<Patient> findByPhone(String phone);
    List<Patient> findAll();
    boolean update(Patient patient);
    boolean delete(Long id);
}
