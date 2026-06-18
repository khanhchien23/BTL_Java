package com.medic.appointment.service.impl;

import com.medic.appointment.model.Admin;
import com.medic.appointment.model.Doctor;
import com.medic.appointment.model.Patient;
import com.medic.appointment.repository.AdminRepository;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public Map<String, Object> login(Map<String, String> payload) {
        String email = payload.get("email");
        String password = payload.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Email và mật khẩu là bắt buộc");
        }

        Admin admin = adminRepository.findByEmail(email.trim()).orElse(null);
        if (admin != null && admin.getPassword().equals(password)) {
            Map<String, Object> res = new HashMap<>();
            res.put("id", admin.getId());
            res.put("fullName", admin.getFullName());
            res.put("email", admin.getEmail());
            res.put("phone", admin.getPhone());
            res.put("role", "ADMIN");
            return res;
        }

        Patient patient = patientRepository.findByEmail(email.trim()).orElse(null);
        if (patient == null) {
            patient = patientRepository.findByPhone(email.trim()).orElse(null);
        }

        if (patient != null && patient.getPassword().equals(password)) {
            Map<String, Object> res = new HashMap<>();
            res.put("id", patient.getId());
            res.put("fullName", patient.getFullName());
            res.put("email", patient.getEmail());
            res.put("phone", patient.getPhone());
            res.put("role", "PATIENT");
            return res;
        }

        Doctor doctor = doctorRepository.findByEmail(email.trim()).orElse(null);
        if (doctor != null && doctor.getPassword() != null && doctor.getPassword().equals(password)) {
            Map<String, Object> docRes = new HashMap<>();
            docRes.put("id", doctor.getId());
            docRes.put("fullName", doctor.getFullName());
            docRes.put("email", doctor.getEmail());
            docRes.put("phone", doctor.getPhone());
            docRes.put("role", "DOCTOR");
            docRes.put("specialtyId", doctor.getSpecialtyId());
            return docRes;
        }

        throw new SecurityException("Email/Số điện thoại hoặc mật khẩu không chính xác");
    }

    @Override
    public Map<String, Object> register(Map<String, String> payload) {
        String fullName = payload.get("fullName");
        String email = payload.get("email");
        String phone = payload.get("phone");
        String password = payload.get("password");

        if (fullName == null || fullName.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ các trường thông tin");
        }

        fullName = fullName.trim();
        email = email.trim();
        phone = phone.trim();

        if (patientRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email này đã được sử dụng");
        }

        if (patientRepository.findByPhone(phone).isPresent()) {
            throw new IllegalArgumentException("Số điện thoại này đã được sử dụng");
        }

        Patient patient = new Patient();
        patient.setFullName(fullName);
        patient.setEmail(email);
        patient.setPhone(phone);
        patient.setPassword(password);

        patient = patientRepository.save(patient);
        Map<String, Object> res = new HashMap<>();
        res.put("id", patient.getId());
        res.put("fullName", patient.getFullName());
        res.put("email", patient.getEmail());
        res.put("phone", patient.getPhone());
        res.put("role", "PATIENT");

        return res;
    }
}
