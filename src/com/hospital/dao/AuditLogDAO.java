package com.hospital.dao;

import com.hospital.model.AuditLog;
import java.util.List;

public interface AuditLogDAO {
    AuditLog logAction(Long userId, String action, String entityName, Long entityId, String ipAddress);
    List<AuditLog> findAll();
    List<AuditLog> findByUserId(Long userId);
    List<AuditLog> findRecent(int limit);
}
