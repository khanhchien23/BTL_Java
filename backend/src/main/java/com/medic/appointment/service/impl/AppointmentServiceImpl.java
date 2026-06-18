package com.medic.appointment.service.impl;

import com.medic.appointment.model.Appointment;
import com.medic.appointment.model.Doctor;
import com.medic.appointment.model.Patient;
import com.medic.appointment.repository.AppointmentRepository;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByIdDesc();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorRelationIdOrderByIdDesc(doctorId);
    }

    @Override
    public List<Appointment> getAppointmentsByPatientId(Long patientId) {
        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found");
        }
        return appointmentRepository.findByPatientIdOrEmailOrPhoneOrderByIdDesc(
                patient.getId(), patient.getEmail(), patient.getPhone()
        );
    }

    @Override
    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    @Override
    public Appointment createAppointment(Map<String, Object> payload) {
        String patientName = (String) payload.get("patientName");
        String patientPhone = (String) payload.get("patientPhone");
        String patientEmail = (String) payload.get("patientEmail");

        if (patientName == null || patientName.trim().isEmpty() ||
            patientPhone == null || patientPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên và số điện thoại là bắt buộc");
        }

        patientName = patientName.trim();
        patientPhone = patientPhone.trim();
        if (patientEmail != null) patientEmail = patientEmail.trim();

        Patient patient = null;
        if (payload.get("patientEmail") != null && !payload.get("patientEmail").toString().trim().isEmpty()) {
            patient = patientRepository.findByEmail(payload.get("patientEmail").toString().trim()).orElse(null);
        }
        if (patient == null && payload.get("patientPhone") != null && !payload.get("patientPhone").toString().trim().isEmpty()) {
            patient = patientRepository.findByPhone(payload.get("patientPhone").toString().trim()).orElse(null);
        }

        Object docIdObj = payload.get("doctorId");
        if (docIdObj == null) {
            throw new IllegalArgumentException("Bác sĩ là bắt buộc");
        }
        Long doctorId = Long.valueOf(docIdObj.toString());
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            throw new IllegalArgumentException("Bác sĩ không tồn tại");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorRelation(doctor);
        appointment.setPatientName(patientName);
        appointment.setPatientPhone(patientPhone);
        appointment.setPatientEmail(patientEmail);
        appointment.setReason((String) payload.get("symptoms"));
        
        String status = (String) payload.get("status");
        appointment.setStatus(status != null ? status : "PENDING");

        String dateStr = (String) payload.get("date");
        LocalDate parsedDate = parseDate(dateStr);
        appointment.setAppointmentDate(parsedDate);

        String timeStr = (String) payload.get("time");
        String finalTime = timeStr != null ? timeStr.trim() : "08:00";
        appointment.setAppointmentTime(finalTime);

        List<String> bookedTimes = appointmentRepository.findBookedTimesByDoctorAndDate(doctorId, parsedDate);
        boolean isBooked = bookedTimes.stream().anyMatch(t -> t != null && t.startsWith(finalTime));
        if (isBooked) {
            throw new IllegalArgumentException("Lịch khám vào thời gian này đã được đặt, vui lòng chọn giờ khác.");
        }

        return appointmentRepository.save(appointment);
    }

    @Override
    public List<String> getBookedTimes(Long doctorId, String date) {
        LocalDate parsedDate = parseDate(date);
        List<String> bookedTimes = appointmentRepository.findBookedTimesByDoctorAndDate(doctorId, parsedDate);
        return bookedTimes.stream()
                .filter(t -> t != null)
                .map(t -> t.length() > 5 ? t.substring(0, 5) : t)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Optional<Appointment> updateStatus(Long id, String status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return appointmentRepository.findById(id).map(appointment -> {
            appointment.setStatus(status);
            return appointmentRepository.save(appointment);
        });
    }

    @Override
    public boolean deleteAppointment(Long id) {
        return appointmentRepository.findById(id).map(appointment -> {
            appointmentRepository.delete(appointment);
            return true;
        }).orElse(false);
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return LocalDate.now();
        }
        try {
            dateStr = dateStr.trim();
            if (dateStr.contains("/")) {
                String[] parts = dateStr.split("/");
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);
                if (year < 100) {
                    year += 2000;
                }
                return LocalDate.of(year, month, day);
            } else if (dateStr.contains("-")) {
                return LocalDate.parse(dateStr);
            }
        } catch (Exception e) {
            System.err.println("Error parsing date '" + dateStr + "': " + e.getMessage());
        }
        return LocalDate.now();
    }
}
