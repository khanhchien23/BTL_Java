package com.medic.appointment.service.impl;

import com.medic.appointment.dto.UserDTO;
import com.medic.appointment.model.Admin;
import com.medic.appointment.model.Doctor;
import com.medic.appointment.model.Patient;
import com.medic.appointment.repository.AdminRepository;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public List<UserDTO> getAllUsers() {
        List<UserDTO> users = new ArrayList<>();
        
        List<Admin> admins = adminRepository.findAll();
        for (Admin a : admins) {
            users.add(new UserDTO(a.getId(), a.getFullName(), a.getEmail(), a.getPhone(), "ADMIN"));
        }
        
        List<Patient> patients = patientRepository.findAll();
        for (Patient p : patients) {
            users.add(new UserDTO(p.getId(), p.getFullName(), p.getEmail(), p.getPhone(), "PATIENT"));
        }
        
        return users;
    }

    private boolean isEmailExists(String email, Long excludeId, String excludeRole) {
        Optional<Doctor> d = doctorRepository.findByEmail(email);
        if (d.isPresent() && !("DOCTOR".equals(excludeRole) && d.get().getId().equals(excludeId))) return true;

        Optional<Admin> a = adminRepository.findByEmail(email);
        if (a.isPresent() && !("ADMIN".equals(excludeRole) && a.get().getId().equals(excludeId))) return true;

        Optional<Patient> p = patientRepository.findByEmail(email);
        if (p.isPresent() && !("PATIENT".equals(excludeRole) && p.get().getId().equals(excludeId))) return true;

        return false;
    }

    @Override
    public UserDTO createUser(UserDTO payload) {
        String role = payload.getRole();
        String email = payload.getEmail();
        
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        
        if (isEmailExists(email.trim(), null, null)) {
            throw new IllegalArgumentException("Email này đã được sử dụng");
        }

        if ("ADMIN".equals(role)) {
            Admin admin = new Admin(payload.getFullName(), payload.getEmail(), payload.getPassword(), payload.getPhone());
            Admin saved = adminRepository.save(admin);
            return new UserDTO(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhone(), "ADMIN");
        } else if ("PATIENT".equals(role)) {
            Patient patient = new Patient(payload.getFullName(), payload.getEmail(), payload.getPassword(), payload.getPhone());
            Patient saved = patientRepository.save(patient);
            return new UserDTO(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhone(), "PATIENT");
        } else {
            throw new IllegalArgumentException("Vai trò không hợp lệ");
        }
    }

    @Override
    public UserDTO updateUser(String role, Long id, UserDTO payload) {
        String email = payload.getEmail();
        
        if (email != null && !email.trim().isEmpty()) {
            if (isEmailExists(email.trim(), id, role.toUpperCase())) {
                throw new IllegalArgumentException("Email này đã được sử dụng");
            }
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            Optional<Admin> opt = adminRepository.findById(id);
            if (opt.isEmpty()) throw new NoSuchElementException("Admin not found");
            Admin admin = opt.get();
            admin.setFullName(payload.getFullName());
            admin.setEmail(payload.getEmail());
            admin.setPhone(payload.getPhone());
            if (payload.getPassword() != null && !payload.getPassword().isEmpty()) {
                admin.setPassword(payload.getPassword());
            }
            Admin saved = adminRepository.save(admin);
            return new UserDTO(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhone(), "ADMIN");
            
        } else if ("PATIENT".equalsIgnoreCase(role)) {
            Optional<Patient> opt = patientRepository.findById(id);
            if (opt.isEmpty()) throw new NoSuchElementException("Patient not found");
            Patient patient = opt.get();
            patient.setFullName(payload.getFullName());
            patient.setEmail(payload.getEmail());
            patient.setPhone(payload.getPhone());
            if (payload.getPassword() != null && !payload.getPassword().isEmpty()) {
                patient.setPassword(payload.getPassword());
            }
            Patient saved = patientRepository.save(patient);
            return new UserDTO(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhone(), "PATIENT");
        }
        
        throw new IllegalArgumentException("Vai trò không hợp lệ");
    }

    @Override
    public boolean deleteUser(String role, Long id) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            if (!adminRepository.existsById(id)) return false;
            if (adminRepository.count() <= 1) {
                throw new IllegalArgumentException("Không thể xóa Admin duy nhất của hệ thống");
            }
            adminRepository.deleteById(id);
            return true;
        } else if ("PATIENT".equalsIgnoreCase(role)) {
            if (!patientRepository.existsById(id)) return false;
            patientRepository.deleteById(id);
            return true;
        }
        throw new IllegalArgumentException("Vai trò không hợp lệ");
    }
}
