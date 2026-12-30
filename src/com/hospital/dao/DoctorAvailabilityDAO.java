package com.hospital.dao;

import com.hospital.model.DoctorAvailability;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

public interface DoctorAvailabilityDAO {
    DoctorAvailability create(DoctorAvailability availability);
    Optional<DoctorAvailability> findById(Long id);
    List<DoctorAvailability> findByDoctorId(Long doctorId);
    List<DoctorAvailability> findByDoctorAndDate(Long doctorId, Date date);
    Optional<DoctorAvailability> findSpecificSlot(Long doctorId, Date date, Time startTime);
    boolean update(DoctorAvailability availability);
    boolean delete(Long id);
}
