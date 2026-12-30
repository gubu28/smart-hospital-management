package com.hospital.dsa;

import com.hospital.model.Patient;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HashMap & HashSet based In-Memory Patient Lookup Cache and Validation Manager.
 *
 * Provides O(1) time complexity for patient profile lookups by ID/phone
 * and instant duplicate validation checking.
 *
 * Time Complexity:
 * - Patient Lookup by ID: O(1) average
 * - Email / Phone Unique Check: O(1) average
 * Space Complexity: O(N)
 */
public class PatientCacheManager {

    private final Map<Long, Patient> patientIdCache = new ConcurrentHashMap<>();
    private final Map<String, Patient> patientPhoneCache = new ConcurrentHashMap<>();
    private final Set<String> registeredEmails = new HashSet<>();

    public void cachePatient(Patient patient, String email) {
        if (patient != null && patient.getId() != null) {
            patientIdCache.put(patient.getId(), patient);
            if (patient.getPhone() != null) {
                patientPhoneCache.put(patient.getPhone(), patient);
            }
            if (email != null) {
                registeredEmails.add(email.toLowerCase());
            }
        }
    }

    public Patient getPatientById(Long id) {
        if (id == null) return null;
        return patientIdCache.get(id);
    }

    public Patient getPatientByPhone(String phone) {
        if (phone == null) return null;
        return patientPhoneCache.get(phone);
    }

    public boolean isEmailRegistered(String email) {
        if (email == null) return false;
        return registeredEmails.contains(email.toLowerCase());
    }

    public void removePatient(Long id, String phone, String email) {
        if (id != null) patientIdCache.remove(id);
        if (phone != null) patientPhoneCache.remove(phone);
        if (email != null) registeredEmails.remove(email.toLowerCase());
    }

    public void clearCache() {
        patientIdCache.clear();
        patientPhoneCache.clear();
        registeredEmails.clear();
    }
}
