package com.hospital.dsa;

import com.hospital.model.Doctor;
import com.hospital.model.DoctorAvailability;

import java.math.BigDecimal;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * High-performance Searching Algorithm Engine for Doctors and Duty Slots.
 *
 * Implements Binary Search on ordered DoctorAvailability time slots,
 * and linear/filtered lookup over Doctor collections.
 *
 * Time Complexity:
 * - Binary Search on Sorted Slots: O(log N)
 * - Multi-criteria Doctor Filtering: O(N)
 * Space Complexity: O(N)
 */
public class DoctorSearchEngine {

    public static List<Doctor> filterDoctors(List<Doctor> doctors, Long departmentId, String specialization, BigDecimal maxFee, Integer minExperience) {
        List<Doctor> result = new ArrayList<>();
        if (doctors == null) return result;

        for (Doctor doc : doctors) {
            if (departmentId != null && !departmentId.equals(doc.getDepartmentId())) {
                continue;
            }
            if (specialization != null && !specialization.trim().isEmpty()) {
                if (doc.getSpecialization() == null || !doc.getSpecialization().toLowerCase().contains(specialization.toLowerCase())) {
                    continue;
                }
            }
            if (maxFee != null && doc.getConsultationFee() != null && doc.getConsultationFee().compareTo(maxFee) > 0) {
                continue;
            }
            if (minExperience != null && doc.getExperienceYears() != null && doc.getExperienceYears() < minExperience) {
                continue;
            }
            result.add(doc);
        }
        return result;
    }

    /**
     * Binary Search implementation for finding exact Doctor Availability slot by Start Time.
     * Requires sorted list of availability slots by start_time.
     */
    public static DoctorAvailability binarySearchSlotByTime(List<DoctorAvailability> slots, Time targetTime) {
        if (slots == null || slots.isEmpty() || targetTime == null) return null;

        // Ensure sorted by start_time
        slots.sort(Comparator.comparing(DoctorAvailability::getStartTime));

        int low = 0;
        int high = slots.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            DoctorAvailability midSlot = slots.get(mid);
            int comp = midSlot.getStartTime().compareTo(targetTime);

            if (comp == 0) {
                return midSlot; // Found exact slot match
            } else if (comp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null; // Slot not found
    }
}
