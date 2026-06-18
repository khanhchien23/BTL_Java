package com.medic.appointment.service;

import com.medic.appointment.model.Doctor;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DoctorService {
    List<Doctor> getAllDoctors();
    List<Doctor> searchDoctors(String keyword, Long specialtyId);
    Optional<Doctor> getDoctorById(Long id);
    Doctor createDoctor(Map<String, Object> payload);
    Optional<Doctor> updateDoctor(Long id, Map<String, Object> payload);
    boolean deleteDoctor(Long id);
}
