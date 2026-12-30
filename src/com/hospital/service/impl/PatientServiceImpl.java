package com.hospital.service.impl;

import com.hospital.dao.*;
import com.hospital.dao.impl.*;
import com.hospital.dsa.PatientCacheManager;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.*;
import com.hospital.service.PatientService;

import java.util.List;

public class PatientServiceImpl implements PatientService {

    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final MedicalRecordDAO medicalRecordDAO;
    private final PrescriptionDAO prescriptionDAO;
    private final BillingDAO billingDAO;
    private final PatientCacheManager patientCacheManager;

    public PatientServiceImpl() {
        this.patientDAO = new PatientDAOImpl();
        this.appointmentDAO = new AppointmentDAOImpl();
        this.medicalRecordDAO = new MedicalRecordDAOImpl();
        this.prescriptionDAO = new PrescriptionDAOImpl();
        this.billingDAO = new BillingDAOImpl();
        this.patientCacheManager = new PatientCacheManager();
    }

    @Override
    public Patient getPatientById(Long patientId) {
        Patient cached = patientCacheManager.getPatientById(patientId);
        if (cached != null) return cached;

        Patient p = patientDAO.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID " + patientId + " not found."));
        patientCacheManager.cachePatient(p, p.getEmail());
        return p;
    }

    @Override
    public Patient getPatientByUserId(Long userId) {
        return patientDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile for user " + userId + " not found."));
    }

    @Override
    public Patient updatePatientProfile(Patient patient) {
        getPatientById(patient.getId()); // Verify existence
        boolean updated = patientDAO.update(patient);
        if (!updated) {
            throw new RuntimeException("Failed to update patient profile.");
        }
        Patient refreshed = getPatientById(patient.getId());
        patientCacheManager.cachePatient(refreshed, refreshed.getEmail());
        return refreshed;
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientDAO.findAll();
    }

    @Override
    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentDAO.findByPatientId(patientId);
    }

    @Override
    public List<MedicalRecord> getPatientMedicalRecords(Long patientId) {
        return medicalRecordDAO.findByPatientId(patientId);
    }

    @Override
    public List<Prescription> getPatientPrescriptions(Long patientId) {
        return prescriptionDAO.findByPatientId(patientId);
    }

    @Override
    public List<Bill> getPatientBills(Long patientId) {
        return billingDAO.findByPatientId(patientId);
    }
}
