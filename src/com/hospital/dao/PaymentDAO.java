package com.hospital.dao;

import com.hospital.model.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentDAO {
    Payment create(Payment payment);
    Optional<Payment> findById(Long id);
    Optional<Payment> findByTransactionReference(String reference);
    List<Payment> findByBillId(Long billId);
    List<Payment> findAll();
}
