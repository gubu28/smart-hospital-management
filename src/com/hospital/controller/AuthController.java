package com.hospital.controller;

import com.hospital.service.AuthService;
import com.hospital.service.impl.AuthServiceImpl;
import com.hospital.util.JSONUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class AuthController implements HttpHandler {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    public void handle(HttpExchange exchange) {
        try {
            // Enable CORS headers
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("POST".equalsIgnoreCase(method) && path.endsWith("/register")) {
                handleRegister(exchange);
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/login")) {
                handleLogin(exchange);
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/logout")) {
                handleLogout(exchange);
            } else {
                sendJsonResponse(exchange, 404, Map.of("error", "Endpoint not found"));
            }
        } catch (Exception e) {
            sendJsonResponse(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    private void handleRegister(HttpExchange exchange) throws Exception {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> req = JSONUtils.parseJsonMap(body);

        Map<String, Object> result = authService.registerPatient(
                req.get("email"),
                req.get("password"),
                req.get("firstName"),
                req.get("lastName"),
                req.get("phone"),
                req.get("dob"),
                req.get("gender"),
                req.get("bloodGroup"),
                req.get("address")
        );
        sendJsonResponse(exchange, 201, result);
    }

    private void handleLogin(HttpExchange exchange) throws Exception {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> req = JSONUtils.parseJsonMap(body);

        Map<String, Object> result = authService.login(req.get("email"), req.get("password"));
        sendJsonResponse(exchange, 200, result);
    }

    private void handleLogout(HttpExchange exchange) throws Exception {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authService.logout(authHeader.substring(7));
        }
        sendJsonResponse(exchange, 200, Map.of("message", "Logged out successfully"));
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
