package com.hospital.service;

import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorAvailability;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface DoctorService {
    Doctor getDoctorById(Long doctorId);
    Doctor getDoctorByUserId(Long userId);
    List<Doctor> getAllDoctors();
    List<Doctor> searchDoctors(Long departmentId, String specialization, BigDecimal maxFee, Integer minExperience, String sortBy);
    List<Department> getAllDepartments();
    DoctorAvailability addAvailabilitySlot(Long doctorId, Date date, Time startTime, Time endTime, Integer maxPatients);
    List<DoctorAvailability> getDoctorAvailability(Long doctorId, Date date);
}
