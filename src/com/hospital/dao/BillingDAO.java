package com.hospital.dao;

import com.hospital.model.Bill;
import java.util.List;
import java.util.Optional;

public interface BillingDAO {
    Bill create(Bill bill);
    Optional<Bill> findById(Long id);
    Optional<Bill> findByAppointmentId(Long appointmentId);
    List<Bill> findByPatientId(Long patientId);
    List<Bill> findAll();
    boolean updateStatus(Long billId, String status);
    boolean update(Bill bill);
    boolean delete(Long id);
}
