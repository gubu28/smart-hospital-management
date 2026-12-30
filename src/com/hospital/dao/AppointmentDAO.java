package com.hospital.dao;

import com.hospital.model.Appointment;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

public interface AppointmentDAO {
    Appointment create(Appointment appointment);
    Optional<Appointment> findById(Long id);
    Optional<Appointment> findByAppointmentNumber(String number);
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByDoctorAndDate(Long doctorId, Date date);
    List<Appointment> findByDateAndStatus(Date date, String status);
    List<Appointment> findAll();
    boolean updateStatus(Long id, String status);
    boolean checkSlotCollision(Long doctorId, Date date, Time time);
    boolean update(Appointment appointment);
    boolean delete(Long id);
}
