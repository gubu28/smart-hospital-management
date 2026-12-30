package com.hospital.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Objects;

public class DoctorAvailability {
    private Long id;
    private Long doctorId;
    private Date availableDate;
    private Time startTime;
    private Time endTime;
    private Integer maxPatients;
    private Boolean isBooked;
    private Timestamp createdAt;

    // Transient
    private String doctorName;

    public DoctorAvailability() {
        this.maxPatients = 10;
        this.isBooked = false;
    }

    public DoctorAvailability(Long id, Long doctorId, Date availableDate, Time startTime, Time endTime, Integer maxPatients, Boolean isBooked) {
        this.id = id;
        this.doctorId = doctorId;
        this.availableDate = availableDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxPatients = maxPatients;
        this.isBooked = isBooked;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public Date getAvailableDate() { return availableDate; }
    public void setAvailableDate(Date availableDate) { this.availableDate = availableDate; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public Integer getMaxPatients() { return maxPatients; }
    public void setMaxPatients(Integer maxPatients) { this.maxPatients = maxPatients; }

    public Boolean getIsBooked() { return isBooked; }
    public void setIsBooked(Boolean isBooked) { this.isBooked = isBooked; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DoctorAvailability that = (DoctorAvailability) o;
        return Objects.equals(id, that.id) || (Objects.equals(doctorId, that.doctorId) && Objects.equals(availableDate, that.availableDate) && Objects.equals(startTime, that.startTime));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, doctorId, availableDate, startTime);
    }
}
