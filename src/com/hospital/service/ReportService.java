package com.hospital.service;

import com.hospital.model.AuditLog;
import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> getAdminDashboardMetrics();
    List<Map<String, Object>> getDoctorPerformanceReport();
    List<Map<String, Object>> getDepartmentRevenueReport();
    List<AuditLog> getRecentAuditLogs(int limit);
}
