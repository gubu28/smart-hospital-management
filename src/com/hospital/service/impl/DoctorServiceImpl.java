package com.hospital.service.impl;

import com.hospital.dao.DepartmentDAO;
import com.hospital.dao.DoctorAvailabilityDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.impl.DepartmentDAOImpl;
import com.hospital.dao.impl.DoctorAvailabilityDAOImpl;
import com.hospital.dao.impl.DoctorDAOImpl;
import com.hospital.dsa.DoctorSearchEngine;
import com.hospital.dsa.DoctorSorter;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.exception.SlotUnavailableException;
import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorAvailability;
import com.hospital.service.DoctorService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

public class DoctorServiceImpl implements DoctorService {

    private final DoctorDAO doctorDAO;
    private final DepartmentDAO departmentDAO;
    private final DoctorAvailabilityDAO availabilityDAO;

    public DoctorServiceImpl() {
        this.doctorDAO = new DoctorDAOImpl();
        this.departmentDAO = new DepartmentDAOImpl();
        this.availabilityDAO = new DoctorAvailabilityDAOImpl();
    }

    @Override
    public Doctor getDoctorById(Long doctorId) {
        return doctorDAO.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID " + doctorId + " not found."));
    }

    @Override
    public Doctor getDoctorByUserId(Long userId) {
        return doctorDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile for user " + userId + " not found."));
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorDAO.findAll();
    }

    @Override
    public List<Doctor> searchDoctors(Long departmentId, String specialization, BigDecimal maxFee, Integer minExperience, String sortBy) {
        List<Doctor> doctors = doctorDAO.findAll();
        // 1. DSA Filtering
        List<Doctor> filtered = DoctorSearchEngine.filterDoctors(doctors, departmentId, specialization, maxFee, minExperience);

        // 2. DSA Sorting using Comparator
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "fee_asc" -> DoctorSorter.sortByFeeAscending(filtered);
                case "fee_desc" -> DoctorSorter.sortByFeeDescending(filtered);
                case "experience" -> DoctorSorter.sortByExperienceDescending(filtered);
                case "name" -> DoctorSorter.sortByName(filtered);
                default -> DoctorSorter.sortByName(filtered);
            }
        }
        return filtered;
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    @Override
    public DoctorAvailability addAvailabilitySlot(Long doctorId, Date date, Time startTime, Time endTime, Integer maxPatients) {
        getDoctorById(doctorId); // Verify doctor existence

        Optional<DoctorAvailability> existing = availabilityDAO.findSpecificSlot(doctorId, date, startTime);
        if (existing.isPresent()) {
            throw new SlotUnavailableException("Availability slot for Doctor at " + startTime + " on " + date + " already exists.");
        }

        DoctorAvailability slot = new DoctorAvailability();
        slot.setDoctorId(doctorId);
        slot.setAvailableDate(date);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setMaxPatients(maxPatients != null ? maxPatients : 10);
        slot.setIsBooked(false);
        return availabilityDAO.create(slot);
    }

    @Override
    public List<DoctorAvailability> getDoctorAvailability(Long doctorId, Date date) {
        if (date != null) {
            return availabilityDAO.findByDoctorAndDate(doctorId, date);
        }
        return availabilityDAO.findByDoctorId(doctorId);
    }
}
