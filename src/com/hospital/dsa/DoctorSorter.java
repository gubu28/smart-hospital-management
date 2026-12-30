package com.hospital.dsa;

import com.hospital.model.Doctor;

import java.util.Comparator;
import java.util.List;

/**
 * Custom Comparators and Sorting Engine for Doctors.
 * Supports sorting doctors dynamically by Consultation Fee, Experience, or Name.
 *
 * Time Complexity: O(N log N) for sorting ArrayList collections.
 * Space Complexity: O(1) auxiliary space.
 */
public class DoctorSorter {

    public static void sortByFeeAscending(List<Doctor> doctors) {
        if (doctors != null) {
            doctors.sort(Comparator.comparing(Doctor::getConsultationFee, Comparator.nullsLast(Comparator.naturalOrder())));
        }
    }

    public static void sortByFeeDescending(List<Doctor> doctors) {
        if (doctors != null) {
            doctors.sort(Comparator.comparing(Doctor::getConsultationFee, Comparator.nullsLast(Comparator.reverseOrder())));
        }
    }

    public static void sortByExperienceDescending(List<Doctor> doctors) {
        if (doctors != null) {
            doctors.sort(Comparator.comparing(Doctor::getExperienceYears, Comparator.nullsLast(Comparator.reverseOrder())));
        }
    }

    public static void sortByName(List<Doctor> doctors) {
        if (doctors != null) {
            doctors.sort(Comparator.comparing(Doctor::getFullName, Comparator.nullsLast(Comparator.naturalOrder())));
        }
    }
}
