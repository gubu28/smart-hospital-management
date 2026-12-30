package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.Bill;
import com.hospital.model.MedicalRecord;
import com.hospital.model.Patient;
import com.hospital.model.Prescription;

import java.util.List;

public interface PatientService {
    Patient getPatientById(Long patientId);
    Patient getPatientByUserId(Long userId);
    Patient updatePatientProfile(Patient patient);
    List<Patient> getAllPatients();
    List<Appointment> getPatientAppointments(Long patientId);
    List<MedicalRecord> getPatientMedicalRecords(Long patientId);
    List<Prescription> getPatientPrescriptions(Long patientId);
    List<Bill> getPatientBills(Long patientId);
}
