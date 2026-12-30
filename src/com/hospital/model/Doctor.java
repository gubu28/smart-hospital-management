package com.hospital.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

public class Doctor {
    private Long id;
    private Long userId;
    private Long departmentId;
    private String firstName;
    private String lastName;
    private String licenseNumber;
    private String specialization;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private Timestamp createdAt;

    // Transient fields
    private String fullName;
    private String departmentName;
    private String email;

    public Doctor() {
        this.consultationFee = BigDecimal.ZERO;
        this.experienceYears = 0;
    }

    public Doctor(Long id, Long userId, Long departmentId, String firstName, String lastName, String licenseNumber, String specialization, Integer experienceYears, BigDecimal consultationFee) {
        this.id = id;
        this.userId = userId;
        this.departmentId = departmentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = getFullName();
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.consultationFee = consultationFee;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
        this.fullName = getFullName();
    }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) {
        this.lastName = lastName;
        this.fullName = getFullName();
    }

    public String getFullName() {
        return "Dr. " + (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Doctor doctor = (Doctor) o;
        return Objects.equals(id, doctor.id) || Objects.equals(licenseNumber, doctor.licenseNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, licenseNumber);
    }

    @Override
    public String toString() {
        return "Doctor{" + "id=" + id + ", name='" + getFullName() + '\'' + ", spec='" + specialization + '\'' + '}';
    }
}
