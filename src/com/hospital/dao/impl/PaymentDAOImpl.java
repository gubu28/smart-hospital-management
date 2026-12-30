package com.hospital.dao.impl;

import com.hospital.dao.PaymentDAO;
import com.hospital.model.Payment;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public Payment create(Payment payment) {
        String sql = "INSERT INTO payments (bill_id, transaction_reference, amount_paid, payment_method, payment_status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, payment.getBillId());
            stmt.setString(2, payment.getTransactionReference());
            stmt.setBigDecimal(3, payment.getAmountPaid());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getPaymentStatus() != null ? payment.getPaymentStatus() : "SUCCESS");

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        payment.setId(rs.getLong(1));
                    }
                }
            }
            return payment;
        } catch (SQLException e) {
            throw new RuntimeException("Error recording payment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding payment by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Payment> findByTransactionReference(String reference) {
        String sql = "SELECT * FROM payments WHERE transaction_reference = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reference);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding payment by reference: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Payment> findByBillId(Long billId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE bill_id = ? ORDER BY payment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, billId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding payments by bill: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY payment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToPayment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing payments: " + e.getMessage(), e);
        }
        return list;
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getLong("id"));
        p.setBillId(rs.getLong("bill_id"));
        p.setTransactionReference(rs.getString("transaction_reference"));
        p.setAmountPaid(rs.getBigDecimal("amount_paid"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setPaymentStatus(rs.getString("payment_status"));
        p.setPaymentDate(rs.getTimestamp("payment_date"));
        return p;
    }
}
