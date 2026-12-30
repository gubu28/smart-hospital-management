package com.hospital.dao;

import com.hospital.model.Prescription;
import com.hospital.model.PrescriptionItem;
import java.util.List;
import java.util.Optional;

public interface PrescriptionDAO {
    Prescription create(Prescription prescription);
    Optional<Prescription> findById(Long id);
    Optional<Prescription> findByMedicalRecordId(Long medicalRecordId);
    List<Prescription> findByPatientId(Long patientId);
    List<PrescriptionItem> findItemsByPrescriptionId(Long prescriptionId);
    boolean addPrescriptionItem(PrescriptionItem item);
    boolean delete(Long id);
}
