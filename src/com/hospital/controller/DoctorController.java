package com.hospital.controller;

import com.hospital.model.Doctor;
import com.hospital.model.DoctorAvailability;
import com.hospital.model.MedicalRecord;
import com.hospital.model.User;
import com.hospital.security.SecurityFilter;
import com.hospital.service.DoctorService;
import com.hospital.service.MedicalRecordService;
import com.hospital.service.impl.DoctorServiceImpl;
import com.hospital.service.impl.MedicalRecordServiceImpl;
import com.hospital.util.DateUtils;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Map;

public class DoctorController implements HttpHandler {

    private final DoctorService doctorService = new DoctorServiceImpl();
    private final MedicalRecordService medicalRecordService = new MedicalRecordServiceImpl();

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

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && path.endsWith("/search")) {
                handleSearch(exchange);
                return;
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/departments")) {
                sendJsonResponse(exchange, 200, doctorService.getAllDepartments());
                return;
            }

            // Protected Doctor Endpoints
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            User user = SecurityFilter.validateAuthorization(authHeader, "DOCTOR");
            Doctor doctor = doctorService.getDoctorByUserId(user.getId());

            if ("GET".equalsIgnoreCase(method) && path.endsWith("/profile")) {
                sendJsonResponse(exchange, 200, doctor);
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/availability")) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> req = JSONUtils.parseJsonMap(body);
                Date date = DateUtils.parseDate(req.get("date"));
                Time start = DateUtils.parseTime(req.get("startTime"));
                Time end = DateUtils.parseTime(req.get("endTime"));
                Integer max = req.get("maxPatients") != null ? Integer.parseInt(req.get("maxPatients")) : 10;

                DoctorAvailability avail = doctorService.addAvailabilitySlot(doctor.getId(), date, start, end, max);
                sendJsonResponse(exchange, 201, avail);
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/diagnose")) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> req = JSONUtils.parseJsonMap(body);

                Long apptId = Long.parseLong(req.get("appointmentId"));
                Long patientId = Long.parseLong(req.get("patientId"));
                String diagnosis = req.get("diagnosis");
                String symptoms = req.get("symptoms");
                String plan = req.get("treatmentPlan");
                String notes = req.get("doctorNotes");

                MedicalRecord record = medicalRecordService.createMedicalRecord(apptId, patientId, doctor.getId(), diagnosis, symptoms, plan, notes);
                sendJsonResponse(exchange, 201, record);
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Doctor API endpoint not found."));
            }
        } catch (Exception e) {
            sendJsonResponse(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    private void handleSearch(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = parseQueryParams(query);

        Long deptId = params.containsKey("departmentId") ? Long.parseLong(params.get("departmentId")) : null;
        String spec = params.get("specialization");
        BigDecimal maxFee = params.containsKey("maxFee") ? new BigDecimal(params.get("maxFee")) : null;
        Integer minExp = params.containsKey("minExperience") ? Integer.parseInt(params.get("minExperience")) : null;
        String sortBy = params.get("sortBy");

        List<Doctor> doctors = doctorService.searchDoctors(deptId, spec, maxFee, minExp, sortBy);
        sendJsonResponse(exchange, 200, doctors);
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = Map.of();
        if (query == null || query.isEmpty()) return map;
        map = new java.util.HashMap<>();
        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length > 1 && !pair[1].isEmpty()) {
                map.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            }
        }
        return map;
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
