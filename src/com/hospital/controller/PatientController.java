package com.hospital.controller;

import com.hospital.model.Patient;
import com.hospital.model.User;
import com.hospital.security.SecurityFilter;
import com.hospital.service.PatientService;
import com.hospital.service.impl.PatientServiceImpl;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class PatientController implements HttpHandler {

    private final PatientService patientService = new PatientServiceImpl();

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
            User user = SecurityFilter.validateAuthorization(authHeader, "PATIENT");

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            Patient patient = patientService.getPatientByUserId(user.getId());

            if ("GET".equalsIgnoreCase(method) && path.endsWith("/profile")) {
                sendJsonResponse(exchange, 200, patient);
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/appointments")) {
                sendJsonResponse(exchange, 200, patientService.getPatientAppointments(patient.getId()));
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/medical-records")) {
                sendJsonResponse(exchange, 200, patientService.getPatientMedicalRecords(patient.getId()));
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/prescriptions")) {
                sendJsonResponse(exchange, 200, patientService.getPatientPrescriptions(patient.getId()));
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/bills")) {
                sendJsonResponse(exchange, 200, patientService.getPatientBills(patient.getId()));
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Patient API endpoint not found."));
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
