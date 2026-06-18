package com.medic.appointment.service.impl;

import com.medic.appointment.model.Patient;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public Patient updatePatientProfile(Long id, Map<String, String> payload) {
        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found");
        }

        String fullName = payload.get("fullName");
        String email = payload.get("email");
        String phone = payload.get("phone");
        String password = payload.get("password");

        if (fullName != null && !fullName.trim().isEmpty()) {
            patient.setFullName(fullName.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            Patient existingEmail = patientRepository.findByEmail(email.trim()).orElse(null);
            if (existingEmail != null && !existingEmail.getId().equals(id)) {
                throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
            }
            patient.setEmail(email.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            Patient existingPatient = patientRepository.findByPhone(phone.trim()).orElse(null);
            if (existingPatient != null && !existingPatient.getId().equals(id)) {
                throw new IllegalArgumentException("Số điện thoại đã được sử dụng bởi tài khoản khác.");
            }
            patient.setPhone(phone.trim());
        }
        if (password != null && !password.trim().isEmpty()) {
            patient.setPassword(password.trim());
        }

        return patientRepository.save(patient);
    }
}
