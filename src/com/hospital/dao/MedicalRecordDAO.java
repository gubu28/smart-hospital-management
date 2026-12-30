package com.hospital.dao;

import com.hospital.model.MedicalRecord;
import java.util.List;
import java.util.Optional;

public interface MedicalRecordDAO {
    MedicalRecord create(MedicalRecord record);
    Optional<MedicalRecord> findById(Long id);
    Optional<MedicalRecord> findByAppointmentId(Long appointmentId);
    List<MedicalRecord> findByPatientId(Long patientId);
    List<MedicalRecord> findByDoctorId(Long doctorId);
    boolean update(MedicalRecord record);
    boolean delete(Long id);
}
