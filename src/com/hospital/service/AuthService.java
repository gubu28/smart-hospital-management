package com.hospital.service;

import com.hospital.model.User;
import java.util.Map;

public interface AuthService {
    Map<String, Object> registerPatient(String email, String password, String firstName, String lastName, String phone, String dob, String gender, String bloodGroup, String address);
    Map<String, Object> login(String email, String password);
    User validateToken(String token, String requiredRole);
    void logout(String token);
}
