package com.hospital.service.impl;

import com.hospital.dao.AuditLogDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.dao.UserDAO;
import com.hospital.dao.impl.AuditLogDAOImpl;
import com.hospital.dao.impl.PatientDAOImpl;
import com.hospital.dao.impl.UserDAOImpl;
import com.hospital.dsa.PatientCacheManager;
import com.hospital.exception.AuthenticationException;
import com.hospital.exception.ValidationException;
import com.hospital.model.Patient;
import com.hospital.model.User;
import com.hospital.security.PasswordHasher;
import com.hospital.security.SecurityFilter;
import com.hospital.security.SessionManager;
import com.hospital.service.AuthService;
import com.hospital.util.DateUtils;
import com.hospital.util.ValidationUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AuthServiceImpl implements AuthService {

    private final UserDAO userDAO;
    private final PatientDAO patientDAO;
    private final AuditLogDAO auditLogDAO;
    private final PatientCacheManager patientCacheManager;

    public AuthServiceImpl() {
        this.userDAO = new UserDAOImpl();
        this.patientDAO = new PatientDAOImpl();
        this.auditLogDAO = new AuditLogDAOImpl();
        this.patientCacheManager = new PatientCacheManager();
    }

    public AuthServiceImpl(UserDAO userDAO, PatientDAO patientDAO, AuditLogDAO auditLogDAO, PatientCacheManager cacheManager) {
        this.userDAO = userDAO;
        this.patientDAO = patientDAO;
        this.auditLogDAO = auditLogDAO;
        this.patientCacheManager = cacheManager;
    }

    @Override
    public Map<String, Object> registerPatient(String email, String password, String firstName, String lastName, String phone, String dob, String gender, String bloodGroup, String address) {
        if (!ValidationUtils.isValidEmail(email)) {
            throw new RuntimeException("Invalid email format.");
        }
        if (password == null || password.length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters.");
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            throw new RuntimeException("Phone number must contain 10-15 digits.");
        }
        if (userDAO.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email '" + email + "' is already registered.");
        }
        if (patientDAO.findByPhone(phone).isPresent()) {
            throw new RuntimeException("Phone number '" + phone + "' is already registered.");
        }

        // 1. Create User Auth record
        User user = new User();
        user.setEmail(email.trim());
        user.setPasswordHash(PasswordHasher.hashPassword(password));
        user.setRole("PATIENT");
        user.setActive(true);
        User createdUser = userDAO.create(user);

        // 2. Create Patient Profile
        Patient patient = new Patient();
        patient.setUserId(createdUser.getId());
        patient.setFirstName(ValidationUtils.sanitizeInput(firstName));
        patient.setLastName(ValidationUtils.sanitizeInput(lastName));
        patient.setPhone(phone.trim());
        patient.setDob(DateUtils.parseDate(dob));
        patient.setGender(gender != null ? gender.toUpperCase() : "MALE");
        patient.setBloodGroup(bloodGroup != null ? bloodGroup.toUpperCase() : "O+");
        patient.setAddress(ValidationUtils.sanitizeInput(address));
        Patient createdPatient = patientDAO.create(patient);

        // Cache in DSA memory
        patientCacheManager.cachePatient(createdPatient, email);
        auditLogDAO.logAction(createdUser.getId(), "REGISTER_PATIENT", "patients", createdPatient.getId(), "127.0.0.1");

        // 3. Create Session Token
        String token = SessionManager.createSession(createdUser);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", createdUser);
        response.put("patient", createdPatient);
        response.put("message", "Registration successful!");
        return response;
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        if (!ValidationUtils.isValidEmail(email)) {
            throw new AuthenticationException("Invalid email address.");
        }
        Optional<User> userOpt = userDAO.findByEmail(email.trim());
        if (userOpt.isEmpty()) {
            throw new AuthenticationException("Invalid credentials. Account not found.");
        }

        User user = userOpt.get();
        if (!user.getActive()) {
            throw new AuthenticationException("Account is disabled. Please contact administration.");
        }

        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials. Password incorrect.");
        }

        String token = SessionManager.createSession(user);
        auditLogDAO.logAction(user.getId(), "USER_LOGIN", "users", user.getId(), "127.0.0.1");

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);

        if ("PATIENT".equalsIgnoreCase(user.getRole())) {
            patientDAO.findByUserId(user.getId()).ifPresent(p -> response.put("patient", p));
        }
        return response;
    }

    @Override
    public User validateToken(String token, String requiredRole) {
        return SecurityFilter.validateAuthorization("Bearer " + token, requiredRole);
    }

    @Override
    public void logout(String token) {
        SessionManager.invalidateSession(token);
    }
}
