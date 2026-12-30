package com.hospital.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

public class Payment {
    private Long id;
    private Long billId;
    private String transactionReference;
    private BigDecimal amountPaid;
    private String paymentMethod; // CARD, UPI, CASH, INSURANCE, NET_BANKING
    private String paymentStatus; // SUCCESS, FAILED, REFUNDED
    private Timestamp paymentDate;

    public Payment() {
        this.paymentStatus = "SUCCESS";
    }

    public Payment(Long id, Long billId, String transactionReference, BigDecimal amountPaid, String paymentMethod, String paymentStatus) {
        this.id = id;
        this.billId = billId;
        this.transactionReference = transactionReference;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBillId() { return billId; }
    public void setBillId(Long billId) { this.billId = billId; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(id, payment.id) || Objects.equals(transactionReference, payment.transactionReference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, transactionReference);
    }
}
