package com.medic.appointment.service;

import com.medic.appointment.model.Appointment;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AppointmentService {
    List<Appointment> getAllAppointments();
    List<Appointment> getAppointmentsByDoctorId(Long doctorId);
    List<Appointment> getAppointmentsByPatientId(Long patientId);
    Optional<Appointment> getAppointmentById(Long id);
    Appointment createAppointment(Map<String, Object> payload);
    List<String> getBookedTimes(Long doctorId, String date);
    Optional<Appointment> updateStatus(Long id, String status);
    boolean deleteAppointment(Long id);
}
