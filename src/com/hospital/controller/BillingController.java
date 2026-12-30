package com.hospital.controller;

import com.hospital.model.Payment;
import com.hospital.model.User;
import com.hospital.security.SecurityFilter;
import com.hospital.service.BillingService;
import com.hospital.service.impl.BillingServiceImpl;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class BillingController implements HttpHandler {

    private final BillingService billingService = new BillingServiceImpl();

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
            User user = SecurityFilter.validateAuthorization(authHeader, null);

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("POST".equalsIgnoreCase(method) && path.endsWith("/pay")) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> req = JSONUtils.parseJsonMap(body);

                Long billId = Long.parseLong(req.get("billId"));
                BigDecimal amount = req.containsKey("amount") ? new BigDecimal(req.get("amount")) : null;
                String methodStr = req.get("paymentMethod");

                Payment payment = billingService.processPayment(billId, amount, methodStr);
                sendJsonResponse(exchange, 200, payment);
            } else if ("GET".equalsIgnoreCase(method) && path.contains("/details")) {
                String query = exchange.getRequestURI().getQuery();
                Long billId = Long.parseLong(query.split("=")[1]);
                sendJsonResponse(exchange, 200, billingService.getBillById(billId));
            } else if ("GET".equalsIgnoreCase(method) && path.endsWith("/all")) {
                SecurityFilter.validateAuthorization(authHeader, "ADMIN");
                sendJsonResponse(exchange, 200, billingService.getAllBills());
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Billing API endpoint not found."));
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
