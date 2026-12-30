package com.hospital.controller;

import com.hospital.model.User;
import com.hospital.security.SecurityFilter;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import com.hospital.service.ReportService;
import com.hospital.service.impl.DoctorServiceImpl;
import com.hospital.service.impl.PatientServiceImpl;
import com.hospital.service.impl.ReportServiceImpl;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class AdminController implements HttpHandler {

    private final ReportService reportService = new ReportServiceImpl();
    private final DoctorService doctorService = new DoctorServiceImpl();
    private final PatientService patientService = new PatientServiceImpl();

    @Override
    public void handle(HttpExchange exchange) {
        try {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            User user = SecurityFilter.validateAuthorization(authHeader, "ADMIN");

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && path.endsWith("/metrics")) {
                sendJsonResponse(exchange, 200, reportService.getAdminDashboardMetrics());
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/doctors")) {
                sendJsonResponse(exchange, 200, doctorService.getAllDoctors());
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/patients")) {
                sendJsonResponse(exchange, 200, patientService.getAllPatients());
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/reports/doctor-performance")) {
                sendJsonResponse(exchange, 200, reportService.getDoctorPerformanceReport());
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/reports/department-revenue")) {
                sendJsonResponse(exchange, 200, reportService.getDepartmentRevenueReport());
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/audit-logs")) {
                sendJsonResponse(exchange, 200, reportService.getRecentAuditLogs(100));
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Admin API endpoint not found."));
            }
        } catch (Exception e) {
            sendJsonResponse(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, Object data) {
        try {
            String json = JSONUtils.toJson(data);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.flush();
            os.close();
        } catch (Exception e) {
            System.err.println("Error writing HTTP response: " + e.getMessage());
        }
    }
}
