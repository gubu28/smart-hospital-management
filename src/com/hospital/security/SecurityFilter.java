package com.hospital.security;

import com.hospital.exception.AuthenticationException;
import com.hospital.model.User;

public class SecurityFilter {

    public static User validateAuthorization(String authHeader, String requiredRole) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AuthenticationException("Missing or invalid Authorization header.");
        }
        String token = authHeader.substring(7).trim();
        SessionManager.UserSession session = SessionManager.getSession(token);

        if (session == null) {
            throw new AuthenticationException("Invalid or expired session token. Please log in again.");
        }

        User user = session.getUser();
        if (requiredRole != null && !requiredRole.trim().isEmpty()) {
            if (!requiredRole.equalsIgnoreCase(user.getRole()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                throw new AuthenticationException("Access Denied. Required role: " + requiredRole + ", User role: " + user.getRole());
            }
        }
        return user;
    }
}
