package com.hospital;

import com.hospital.controller.*;
import com.hospital.dao.DepartmentDAO;
import com.hospital.dao.UserDAO;
import com.hospital.dao.impl.DepartmentDAOImpl;
import com.hospital.dao.impl.UserDAOImpl;
import com.hospital.model.Department;
import com.hospital.model.User;
import com.hospital.security.PasswordHasher;
import com.hospital.util.DBConnection;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class MainApplication {

    private static final int PORT = 8080;
    private static final String WEB_ROOT = "web";

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("  SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM (JAVA 17 / DSA)");
        System.out.println("============================================================================");

        // 1. Initialize Database Connection & Default Admin/Department Seeding
        initializeDatabaseDefaults();

        try {
            // 2. Start Java Built-in HttpServer
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

            // Register API Handlers
            server.createContext("/api/auth", new AuthController());
            server.createContext("/api/patient", new PatientController());
            server.createContext("/api/doctor", new DoctorController());
            server.createContext("/api/appointments", new AppointmentController());
            server.createContext("/api/billing", new BillingController());
            server.createContext("/api/admin", new AdminController());

            // Register Static File Handler for Frontend Web Pages
            server.createContext("/", new StaticFileHandler());

            server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
            server.start();

            System.out.println(">> Hospital Server successfully started on http://localhost:" + PORT);
            System.out.println(">> Database Mode: " + (DBConnection.isInMemoryMode() ? "Embedded H2 (Standalone)" : "MySQL 8 Relational DB"));
            System.out.println("============================================================================");
        } catch (IOException e) {
            System.err.println("Failed to start HTTP server: " + e.getMessage());
        }
    }

    private static void initializeDatabaseDefaults() {
        try {
            UserDAO userDAO = new UserDAOImpl();
            if (userDAO.findByEmail("admin@hospital.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@hospital.com");
                admin.setPasswordHash(PasswordHasher.hashPassword("Password@123"));
                admin.setRole("ADMIN");
                admin.setActive(true);
                userDAO.create(admin);
                System.out.println("[DB Seed] Default Admin User Created: admin@hospital.com");
            }

            DepartmentDAO deptDAO = new DepartmentDAOImpl();
            if (deptDAO.findAll().isEmpty()) {
                deptDAO.create(new Department(null, "CARD", "Cardiology", "Heart and cardiovascular system medical diagnosis."));
                deptDAO.create(new Department(null, "NEUR", "Neurology", "Brain and nervous system disorders."));
                deptDAO.create(new Department(null, "ORTH", "Orthopedics", "Musculoskeletal surgical care."));
                deptDAO.create(new Department(null, "PEDI", "Pediatrics", "Infant and pediatric healthcare."));
                deptDAO.create(new Department(null, "EMER", "Emergency & Trauma", "24/7 acute trauma medicine."));
                System.out.println("[DB Seed] Default Hospital Departments Created.");
            }
        } catch (Exception e) {
            System.err.println("Warning: Default database seed notice: " + e.getMessage());
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            File file = new File(WEB_ROOT + path);
            if (!file.exists() || file.isDirectory()) {
                file = new File(WEB_ROOT + "/index.html");
            }

            if (!file.exists()) {
                String response = "404 - File Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            String contentType = getContentType(file.getName());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = exchange.getResponseBody()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, count);
                }
            }
        }

        private String getContentType(String fileName) {
            if (fileName.endsWith(".html") || fileName.endsWith(".htm")) return "text/html; charset=UTF-8";
            if (fileName.endsWith(".css")) return "text/css";
            if (fileName.endsWith(".js")) return "application/javascript";
            if (fileName.endsWith(".json")) return "application/json";
            if (fileName.endsWith(".png")) return "image/png";
            if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
            if (fileName.endsWith(".svg")) return "image/svg+xml";
            return "text/plain";
        }
    }
}
