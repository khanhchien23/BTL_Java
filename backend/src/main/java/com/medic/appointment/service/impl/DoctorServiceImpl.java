package com.medic.appointment.service.impl;

import com.medic.appointment.model.Doctor;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.SpecialtyRepository;
import com.medic.appointment.repository.AdminRepository;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public List<Doctor> searchDoctors(String keyword, Long specialtyId) {
        String cleanKeyword = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();
        return doctorRepository.searchDoctors(cleanKeyword, specialtyId);
    }

    @Override
    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    @Override
    public Doctor createDoctor(Map<String, Object> payload) {
        Doctor doctor = new Doctor();
        mapPayloadToDoctor(payload, doctor);
        
        // Validation: email must be unique and not null/empty
        String email = doctor.getEmail();
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email bác sĩ không được để trống");
        }
        if (isEmailExists(email.trim(), null)) {
            throw new IllegalArgumentException("Email này đã được sử dụng");
        }
        
        // Validation: password must be set when creating
        if (doctor.getPassword() == null || doctor.getPassword().trim().isEmpty()) {
            doctor.setPassword("doctor123"); // Default password if not provided
        }
        
        return doctorRepository.save(doctor);
    }

    @Override
    public Optional<Doctor> updateDoctor(Long id, Map<String, Object> payload) {
        return doctorRepository.findById(id).map(doctor -> {
            mapPayloadToDoctor(payload, doctor);
            
            String email = doctor.getEmail();
            if (email != null && !email.trim().isEmpty()) {
                if (isEmailExists(email.trim(), id)) {
                    throw new IllegalArgumentException("Email này đã được sử dụng");
                }
            }
            
            return doctorRepository.save(doctor);
        });
    }

    @Override
    public boolean deleteDoctor(Long id) {
        return doctorRepository.findById(id).map(doctor -> {
            doctorRepository.delete(doctor);
            return true;
        }).orElse(false);
    }

    private boolean isEmailExists(String email, Long excludeId) {
        Optional<Doctor> d = doctorRepository.findByEmail(email);
        if (d.isPresent() && !d.get().getId().equals(excludeId)) return true;

        if (adminRepository.findByEmail(email).isPresent()) return true;
        if (patientRepository.findByEmail(email).isPresent()) return true;

        return false;
    }

    private void mapPayloadToDoctor(Map<String, Object> payload, Doctor doctor) {
        if (payload.containsKey("name")) doctor.setFullName((String) payload.get("name"));
        if (payload.containsKey("phone")) doctor.setPhone((String) payload.get("phone"));
        if (payload.containsKey("email")) doctor.setEmail((String) payload.get("email"));
        
        if (payload.containsKey("password")) {
            String password = (String) payload.get("password");
            if (password != null && !password.trim().isEmpty()) {
                doctor.setPassword(password);
            }
        }
        
        if (payload.containsKey("experience")) doctor.setExperience((String) payload.get("experience"));
        if (payload.containsKey("image")) doctor.setImage((String) payload.get("image"));
        if (payload.containsKey("schedule")) doctor.setSchedule((String) payload.get("schedule"));
        
        if (payload.containsKey("available")) {
            Object avail = payload.get("available");
            if (avail instanceof Boolean) {
                doctor.setAvailable((Boolean) avail);
            } else if (avail != null) {
                doctor.setAvailable(Boolean.valueOf(avail.toString()));
            }
        }
        
        if (payload.containsKey("specialtyId")) {
            Object specIdObj = payload.get("specialtyId");
            if (specIdObj != null) {
                Long specialtyId = Long.valueOf(specIdObj.toString());
                specialtyRepository.findById(specialtyId).ifPresentOrElse(
                    doctor::setSpecialtyRelation,
                    () -> doctor.setSpecialtyRelation(null)
                );
            } else {
                doctor.setSpecialtyRelation(null);
            }
        }
    }
}
