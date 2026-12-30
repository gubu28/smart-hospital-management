package com.hospital.controller;

import com.hospital.model.Appointment;
import com.hospital.model.User;
import com.hospital.security.SecurityFilter;
import com.hospital.service.AppointmentService;
import com.hospital.service.impl.AppointmentServiceImpl;
import com.hospital.util.DateUtils;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;

public class AppointmentController implements HttpHandler {

    private final AppointmentService appointmentService = new AppointmentServiceImpl();

    @Override
    public void handle(HttpExchange exchange) {
        try {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("POST".equalsIgnoreCase(method) && path.endsWith("/book")) {
                User user = SecurityFilter.validateAuthorization(authHeader, null);
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> req = JSONUtils.parseJsonMap(body);

                Long patientId = Long.parseLong(req.get("patientId"));
                Long doctorId = Long.parseLong(req.get("doctorId"));
                Date date = DateUtils.parseDate(req.get("appointmentDate"));
                Time time = DateUtils.parseTime(req.get("appointmentTime"));
                String priority = req.get("priorityLevel");
                String reason = req.get("reason");

                Appointment app = appointmentService.bookAppointment(patientId, doctorId, date, time, priority, reason);
                sendJsonResponse(exchange, 201, app);
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/cancel")) {
                User user = SecurityFilter.validateAuthorization(authHeader, "PATIENT");
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> req = JSONUtils.parseJsonMap(body);

                Long apptId = Long.parseLong(req.get("appointmentId"));
                Long patientId = Long.parseLong(req.get("patientId"));

                boolean canceled = appointmentService.cancelAppointment(apptId, patientId);
                sendJsonResponse(exchange, 200, Map.of("success", canceled, "message", "Appointment cancelled."));
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/next-queue")) {
                SecurityFilter.validateAuthorization(authHeader, "DOCTOR");
                Map<String, Object> nextResult = appointmentService.processNextInQueue();
                sendJsonResponse(exchange, 200, nextResult);
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/queue-status")) {
                Map<String, Object> queueStatus = new HashMap<>();
                queueStatus.put("emergencyQueue", appointmentService.getQueuedEmergencyAppointments());
                queueStatus.put("normalQueue", appointmentService.getQueuedNormalAppointments());
                sendJsonResponse(exchange, 200, queueStatus);
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Appointment API endpoint not found."));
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
