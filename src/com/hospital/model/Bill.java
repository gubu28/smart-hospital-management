package com.hospital.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

public class Bill {
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private BigDecimal consultationFee;
    private BigDecimal medicineFee;
    private BigDecimal testFee;
    private BigDecimal otherCharges;
    private BigDecimal totalAmount;
    private String paymentStatus; // PENDING, PAID, PARTIAL, CANCELLED
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient
    private String patientName;
    private String appointmentNumber;

    public Bill() {
        this.consultationFee = BigDecimal.ZERO;
        this.medicineFee = BigDecimal.ZERO;
        this.testFee = BigDecimal.ZERO;
        this.otherCharges = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.paymentStatus = "PENDING";
    }

    public Bill(Long id, Long appointmentId, Long patientId, BigDecimal consultationFee, BigDecimal medicineFee, BigDecimal testFee, BigDecimal otherCharges, String paymentStatus) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.consultationFee = consultationFee;
        this.medicineFee = medicineFee;
        this.testFee = testFee;
        this.otherCharges = otherCharges;
        this.paymentStatus = paymentStatus;
        calculateTotal();
    }

    public void calculateTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        if (consultationFee != null) sum = sum.add(consultationFee);
        if (medicineFee != null) sum = sum.add(medicineFee);
        if (testFee != null) sum = sum.add(testFee);
        if (otherCharges != null) sum = sum.add(otherCharges);
        this.totalAmount = sum;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; calculateTotal(); }

    public BigDecimal getMedicineFee() { return medicineFee; }
    public void setMedicineFee(BigDecimal medicineFee) { this.medicineFee = medicineFee; calculateTotal(); }

    public BigDecimal getTestFee() { return testFee; }
    public void setTestFee(BigDecimal testFee) { this.testFee = testFee; calculateTotal(); }

    public BigDecimal getOtherCharges() { return otherCharges; }
    public void setOtherCharges(BigDecimal otherCharges) { this.otherCharges = otherCharges; calculateTotal(); }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getAppointmentNumber() { return appointmentNumber; }
    public void setAppointmentNumber(String appointmentNumber) { this.appointmentNumber = appointmentNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bill bill = (Bill) o;
        return Objects.equals(id, bill.id) || Objects.equals(appointmentId, bill.appointmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, appointmentId);
    }
}
