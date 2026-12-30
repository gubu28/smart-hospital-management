package com.hospital.service;

import com.hospital.model.Appointment;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Map;

public interface AppointmentService {
    Appointment bookAppointment(Long patientId, Long doctorId, Date date, Time time, String priorityLevel, String reason);
    Appointment getAppointmentById(Long id);
    Appointment getAppointmentByNumber(String number);
    List<Appointment> getPatientAppointments(Long patientId);
    List<Appointment> getDoctorAppointments(Long doctorId, Date date);
    List<Appointment> getTodayAppointments();
    Map<String, Object> processNextInQueue();
    boolean cancelAppointment(Long appointmentId, Long patientId);
    boolean updateStatus(Long appointmentId, String newStatus);
    List<Appointment> getQueuedEmergencyAppointments();
    List<Appointment> getQueuedNormalAppointments();
}
