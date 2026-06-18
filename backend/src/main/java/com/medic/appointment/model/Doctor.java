package com.medic.appointment.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "specialty_id")
    @JsonIgnore
    private Specialty specialtyRelation;

    @Column(length = 15)
    private String phone;

    @Column(length = 100)
    private String experience;

    @Column(length = 255)
    private String image;

    @Column(length = 100)
    private String schedule;

    private Boolean available = true;

    @Column(length = 100, unique = true)
    private String email;

    @Column(length = 255)
    private String password;

    // Constructors
    public Doctor() {}

    public Doctor(String fullName, Specialty specialtyRelation, String phone, String experience, String image, String schedule, Boolean available, String email, String password) {
        this.fullName = fullName;
        this.specialtyRelation = specialtyRelation;
        this.phone = phone;
        this.experience = experience;
        this.image = image;
        this.schedule = schedule;
        this.available = available;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Specialty getSpecialtyRelation() {
        return specialtyRelation;
    }

    public void setSpecialtyRelation(Specialty specialtyRelation) {
        this.specialtyRelation = specialtyRelation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Jackson mappings for frontend compatibility
    @JsonProperty("name")
    public String getName() {
        return fullName;
    }

    @JsonProperty("name")
    public void setName(String name) {
        this.fullName = name;
    }

    @JsonProperty("specialtyId")
    public Long getSpecialtyId() {
        return specialtyRelation != null ? specialtyRelation.getId() : null;
    }

    @JsonProperty("specialty")
    public String getSpecialtyName() {
        return specialtyRelation != null ? specialtyRelation.getName() : null;
    }
}
