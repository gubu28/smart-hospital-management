package com.hospital.security;

import com.hospital.model.User;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private static final Map<String, UserSession> SESSIONS = new ConcurrentHashMap<>();

    public static class UserSession {
        private final String token;
        private final User user;
        private final long createdAt;
        private long lastAccessedAt;

        public UserSession(String token, User user) {
            this.token = token;
            this.user = user;
            this.createdAt = System.currentTimeMillis();
            this.lastAccessedAt = System.currentTimeMillis();
        }

        public String getToken() { return token; }
        public User getUser() { return user; }
        public long getLastAccessedAt() { return lastAccessedAt; }
        public void touch() { this.lastAccessedAt = System.currentTimeMillis(); }
    }

    public static String createSession(User user) {
        String token = UUID.randomUUID().toString();
        UserSession session = new UserSession(token, user);
        SESSIONS.put(token, session);
        return token;
    }

    public static UserSession getSession(String token) {
        if (token == null) return null;
        UserSession session = SESSIONS.get(token);
        if (session != null) {
            session.touch();
        }
        return session;
    }

    public static void invalidateSession(String token) {
        if (token != null) {
            SESSIONS.remove(token);
        }
    }
}
