package com.hospital.dao.impl;

import com.hospital.dao.AuditLogDAO;
import com.hospital.model.AuditLog;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAOImpl implements AuditLogDAO {

    @Override
    public AuditLog logAction(Long userId, String action, String entityName, Long entityId, String ipAddress) {
        AuditLog auditLog = new AuditLog(null, userId, action, entityName, entityId, ipAddress);
        String sql = "INSERT INTO audit_logs (user_id, action, entity_name, entity_id, ip_address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (userId != null) stmt.setLong(1, userId);
            else stmt.setNull(1, Types.BIGINT);

            stmt.setString(2, action);
            stmt.setString(3, entityName);

            if (entityId != null) stmt.setLong(4, entityId);
            else stmt.setNull(4, Types.BIGINT);

            stmt.setString(5, ipAddress != null ? ipAddress : "127.0.0.1");

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        auditLog.setId(rs.getLong(1));
                    }
                }
            }
            return auditLog;
        } catch (SQLException e) {
            // Log to stdout if audit logging table write fails so main operation is not blocked
            System.err.println("Audit log write error: " + e.getMessage());
            return auditLog;
        }
    }

    @Override
    public List<AuditLog> findAll() {
        return findRecent(500);
    }

    @Override
    public List<AuditLog> findByUserId(Long userId) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs WHERE user_id = ? ORDER BY timestamp DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAuditLog(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching audit logs for user: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<AuditLog> findRecent(int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAuditLog(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching recent audit logs: " + e.getMessage(), e);
        }
        return list;
    }

    private AuditLog mapResultSetToAuditLog(ResultSet rs) throws SQLException {
        AuditLog a = new AuditLog();
        a.setId(rs.getLong("id"));
        long uid = rs.getLong("user_id");
        if (!rs.wasNull()) a.setUserId(uid);
        a.setAction(rs.getString("action"));
        a.setEntityName(rs.getString("entity_name"));
        long eid = rs.getLong("entity_id");
        if (!rs.wasNull()) a.setEntityId(eid);
        a.setIpAddress(rs.getString("ip_address"));
        a.setTimestamp(rs.getTimestamp("timestamp"));
        return a;
    }
}
