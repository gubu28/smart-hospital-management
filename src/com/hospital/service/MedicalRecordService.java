package com.hospital.service;

import com.hospital.model.MedicalRecord;
import com.hospital.model.Prescription;
import com.hospital.model.PrescriptionItem;

import java.util.List;

public interface MedicalRecordService {
    MedicalRecord createMedicalRecord(Long appointmentId, Long patientId, Long doctorId, String diagnosis, String symptoms, String treatmentPlan, String doctorNotes);
    Prescription createPrescription(Long medicalRecordId, Long patientId, Long doctorId, String notes, List<PrescriptionItem> items);
    MedicalRecord getMedicalRecordById(Long id);
    MedicalRecord getMedicalRecordByAppointmentId(Long appointmentId);
    List<MedicalRecord> getPatientMedicalRecords(Long patientId);
    Prescription getPrescriptionByRecordId(Long recordId);
}
