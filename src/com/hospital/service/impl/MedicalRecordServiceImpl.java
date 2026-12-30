package com.hospital.service.impl;

import com.hospital.dao.*;
import com.hospital.dao.impl.*;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.MedicalRecord;
import com.hospital.model.Prescription;
import com.hospital.model.PrescriptionItem;
import com.hospital.service.MedicalRecordService;
import com.hospital.util.DateUtils;

import java.util.List;

public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordDAO medicalRecordDAO;
    private final PrescriptionDAO prescriptionDAO;
    private final AppointmentDAO appointmentDAO;
    private final AuditLogDAO auditLogDAO;

    public MedicalRecordServiceImpl() {
        this.medicalRecordDAO = new MedicalRecordDAOImpl();
        this.prescriptionDAO = new PrescriptionDAOImpl();
        this.appointmentDAO = new AppointmentDAOImpl();
        this.auditLogDAO = new AuditLogDAOImpl();
    }

    @Override
    public MedicalRecord createMedicalRecord(Long appointmentId, Long patientId, Long doctorId, String diagnosis, String symptoms, String treatmentPlan, String doctorNotes) {
        MedicalRecord mr = new MedicalRecord();
        mr.setAppointmentId(appointmentId);
        mr.setPatientId(patientId);
        mr.setDoctorId(doctorId);
        mr.setDiagnosis(diagnosis);
        mr.setSymptoms(symptoms);
        mr.setTreatmentPlan(treatmentPlan);
        mr.setDoctorNotes(doctorNotes);

        MedicalRecord created = medicalRecordDAO.create(mr);

        // Update appointment status to COMPLETED
        appointmentDAO.updateStatus(appointmentId, "COMPLETED");
        auditLogDAO.logAction(null, "ADD_DIAGNOSIS", "medical_records", created.getId(), "127.0.0.1");

        return created;
    }

    @Override
    public Prescription createPrescription(Long medicalRecordId, Long patientId, Long doctorId, String notes, List<PrescriptionItem> items) {
        Prescription p = new Prescription();
        p.setMedicalRecordId(medicalRecordId);
        p.setPatientId(patientId);
        p.setDoctorId(doctorId);
        p.setIssueDate(DateUtils.getCurrentDate());
        p.setNotes(notes);
        p.setItems(items);

        return prescriptionDAO.create(p);
    }

    @Override
    public MedicalRecord getMedicalRecordById(Long id) {
        return medicalRecordDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record ID " + id + " not found."));
    }

    @Override
    public MedicalRecord getMedicalRecordByAppointmentId(Long appointmentId) {
        return medicalRecordDAO.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record for appointment " + appointmentId + " not found."));
    }

    @Override
    public List<MedicalRecord> getPatientMedicalRecords(Long patientId) {
        return medicalRecordDAO.findByPatientId(patientId);
    }

    @Override
    public Prescription getPrescriptionByRecordId(Long recordId) {
        return prescriptionDAO.findByMedicalRecordId(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription for record " + recordId + " not found."));
    }
}
