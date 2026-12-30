package com.hospital.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Objects;

public class Appointment implements Comparable<Appointment> {
    private Long id;
    private String appointmentNumber;
    private Long patientId;
    private Long doctorId;
    private Date appointmentDate;
    private Time appointmentTime;
    private String priorityLevel; // CRITICAL, EMERGENCY, URGENT, NORMAL
    private String status;        // SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    private String reason;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient Display Fields
    private String patientName;
    private String patientPhone;
    private String doctorName;
    private String departmentName;

    public Appointment() {
        this.priorityLevel = "NORMAL";
        this.status = "SCHEDULED";
    }

    public Appointment(Long id, String appointmentNumber, Long patientId, Long doctorId, Date appointmentDate, Time appointmentTime, String priorityLevel, String status, String reason) {
        this.id = id;
        this.appointmentNumber = appointmentNumber;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.priorityLevel = priorityLevel;
        this.status = status;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAppointmentNumber() { return appointmentNumber; }
    public void setAppointmentNumber(String appointmentNumber) { this.appointmentNumber = appointmentNumber; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public Date getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(Date appointmentDate) { this.appointmentDate = appointmentDate; }

    public Time getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(Time appointmentTime) { this.appointmentTime = appointmentTime; }

    public String getPriorityLevel() { return priorityLevel; }
    public void setPriorityLevel(String priorityLevel) { this.priorityLevel = priorityLevel; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientPhone() { return patientPhone; }
    public void setPatientPhone(String patientPhone) { this.patientPhone = patientPhone; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    // Converts Priority string to integer rank for PriorityQueue (CRITICAL=1, EMERGENCY=2, URGENT=3, NORMAL=4)
    public int getPriorityWeight() {
        if (priorityLevel == null) return 4;
        return switch (priorityLevel.toUpperCase()) {
            case "CRITICAL" -> 1;
            case "EMERGENCY" -> 2;
            case "URGENT" -> 3;
            default -> 4;
        };
    }

    @Override
    public int compareTo(Appointment o) {
        if (o == null) return -1;
        int weightCompare = Integer.compare(this.getPriorityWeight(), o.getPriorityWeight());
        if (weightCompare != 0) {
            return weightCompare;
        }
        // If weights are equal, sort by appointment date & time
        if (this.appointmentDate != null && o.appointmentDate != null) {
            int dateCompare = this.appointmentDate.compareTo(o.appointmentDate);
            if (dateCompare != 0) return dateCompare;
        }
        if (this.appointmentTime != null && o.appointmentTime != null) {
            return this.appointmentTime.compareTo(o.appointmentTime);
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(id, that.id) || Objects.equals(appointmentNumber, that.appointmentNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, appointmentNumber);
    }

    @Override
    public String toString() {
        return "Appointment{" + "no='" + appointmentNumber + '\'' + ", priority='" + priorityLevel + '\'' + ", status='" + status + '\'' + '}';
    }
}
