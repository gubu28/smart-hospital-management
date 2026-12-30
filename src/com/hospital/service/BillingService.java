package com.hospital.service;

import com.hospital.model.Bill;
import com.hospital.model.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface BillingService {
    Bill getBillById(Long billId);
    Bill getBillByAppointmentId(Long appointmentId);
    List<Bill> getPatientBills(Long patientId);
    List<Bill> getAllBills();
    Bill updateBillFees(Long billId, BigDecimal consultationFee, BigDecimal medicineFee, BigDecimal testFee, BigDecimal otherCharges);
    Payment processPayment(Long billId, BigDecimal amount, String paymentMethod);
}
