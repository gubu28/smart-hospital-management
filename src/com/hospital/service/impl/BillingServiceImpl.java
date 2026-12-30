package com.hospital.service.impl;

import com.hospital.dao.AuditLogDAO;
import com.hospital.dao.BillingDAO;
import com.hospital.dao.PaymentDAO;
import com.hospital.dao.impl.AuditLogDAOImpl;
import com.hospital.dao.impl.BillingDAOImpl;
import com.hospital.dao.impl.PaymentDAOImpl;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.Bill;
import com.hospital.model.Payment;
import com.hospital.service.BillingService;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class BillingServiceImpl implements BillingService {

    private final BillingDAO billingDAO;
    private final PaymentDAO paymentDAO;
    private final AuditLogDAO auditLogDAO;

    public BillingServiceImpl() {
        this.billingDAO = new BillingDAOImpl();
        this.paymentDAO = new PaymentDAOImpl();
        this.auditLogDAO = new AuditLogDAOImpl();
    }

    @Override
    public Bill getBillById(Long billId) {
        return billingDAO.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill ID " + billId + " not found."));
    }

    @Override
    public Bill getBillByAppointmentId(Long appointmentId) {
        return billingDAO.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill for appointment " + appointmentId + " not found."));
    }

    @Override
    public List<Bill> getPatientBills(Long patientId) {
        return billingDAO.findByPatientId(patientId);
    }

    @Override
    public List<Bill> getAllBills() {
        return billingDAO.findAll();
    }

    @Override
    public Bill updateBillFees(Long billId, BigDecimal consultationFee, BigDecimal medicineFee, BigDecimal testFee, BigDecimal otherCharges) {
        Bill bill = getBillById(billId);
        if (consultationFee != null) bill.setConsultationFee(consultationFee);
        if (medicineFee != null) bill.setMedicineFee(medicineFee);
        if (testFee != null) bill.setTestFee(testFee);
        if (otherCharges != null) bill.setOtherCharges(otherCharges);

        billingDAO.update(bill);
        return getBillById(billId);
    }

    @Override
    public Payment processPayment(Long billId, BigDecimal amount, String paymentMethod) {
        Bill bill = getBillById(billId);
        if ("PAID".equalsIgnoreCase(bill.getPaymentStatus())) {
            throw new RuntimeException("Bill " + billId + " is already paid in full.");
        }

        String txnRef = "TXN-" + (paymentMethod != null ? paymentMethod.toUpperCase() : "CARD") + "-" +
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + "-" + (new Random().nextInt(9000) + 1000);

        Payment payment = new Payment();
        payment.setBillId(billId);
        payment.setTransactionReference(txnRef);
        payment.setAmountPaid(amount != null ? amount : bill.getTotalAmount());
        payment.setPaymentMethod(paymentMethod != null ? paymentMethod.toUpperCase() : "CARD");
        payment.setPaymentStatus("SUCCESS");

        Payment createdPayment = paymentDAO.create(payment);

        // Update bill status to PAID
        billingDAO.updateStatus(billId, "PAID");

        auditLogDAO.logAction(null, "PROCESS_PAYMENT", "payments", createdPayment.getId(), "127.0.0.1");
        return createdPayment;
    }
}
