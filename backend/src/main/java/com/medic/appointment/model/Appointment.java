package com.medic.appointment.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    @JsonIgnore
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    @JsonIgnore
    private Doctor doctorRelation;

    @Column(name = "patient_name", nullable = false, length = 100)
    @JsonProperty("patientName")
    private String patientName;

    @Column(name = "patient_phone", nullable = false, length = 15)
    @JsonProperty("patientPhone")
    private String patientPhone;

    @Column(name = "patient_email", length = 100)
    @JsonProperty("patientEmail")
    private String patientEmail;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false, columnDefinition = "TIME")
    private String appointmentTime;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, CONFIRMED, CANCELLED, COMPLETED

    @Column(name = "create_at", insertable = false, updatable = false)
    private LocalDateTime createAt;

    // Constructors
    public Appointment() {}

    public Appointment(Patient patient, Doctor doctorRelation, String patientName, String patientPhone, String patientEmail, LocalDate appointmentDate, String appointmentTime, String reason, String status) {
        this.patient = patient;
        this.doctorRelation = doctorRelation;
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.patientEmail = patientEmail;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.reason = reason;
        this.setStatus(status);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctorRelation() {
        return doctorRelation;
    }

    public void setDoctorRelation(Doctor doctorRelation) {
        this.doctorRelation = doctorRelation;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public void setPatientEmail(String patientEmail) {
        this.patientEmail = patientEmail;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null) {
            this.status = status.toUpperCase();
        } else {
            this.status = "PENDING";
        }
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }

    // Jackson mappings for frontend compatibility
    @JsonProperty("doctorId")
    public Long getDoctorId() {
        return doctorRelation != null ? doctorRelation.getId() : null;
    }

    @JsonProperty("doctorName")
    public String getDoctorName() {
        return doctorRelation != null ? doctorRelation.getName() : null;
    }

    @JsonProperty("specialty")
    public String getSpecialty() {
        return doctorRelation != null ? doctorRelation.getSpecialtyName() : null;
    }

    @JsonProperty("date")
    public String getDateString() {
        return appointmentDate != null ? appointmentDate.toString() : "";
    }

    @JsonProperty("time")
    public String getTimeString() {
        return appointmentTime;
    }

    @JsonProperty("symptoms")
    public String getSymptoms() {
        return reason;
    }

    @JsonProperty("symptoms")
    public void setSymptoms(String symptoms) {
        this.reason = symptoms;
    }

    @JsonProperty("status")
    public String getStatusLower() {
        return status != null ? status.toLowerCase() : "pending";
    }
}
