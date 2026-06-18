package com.medic.appointment.service.impl;

import com.medic.appointment.model.Appointment;
import com.medic.appointment.model.MedicalRecord;
import com.medic.appointment.repository.AppointmentRepository;
import com.medic.appointment.repository.MedicalRecordRepository;
import com.medic.appointment.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Override
    public Optional<MedicalRecord> getByAppointmentId(Long appointmentId) {
        return medicalRecordRepository.findByAppointmentRelationId(appointmentId);
    }

    @Override
    public MedicalRecord saveOrUpdateMedicalRecord(Long appointmentId, Map<String, String> payload) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) {
            throw new IllegalArgumentException("Lịch khám không tồn tại");
        }

        String diagnosis = payload.get("diagnosis");
        String prescription = payload.get("prescription");
        String notes = payload.get("notes");

        MedicalRecord record = medicalRecordRepository.findByAppointmentRelationId(appointmentId).orElse(new MedicalRecord());
        record.setAppointmentRelation(appointment);
        record.setDiagnosis(diagnosis);
        record.setPrescription(prescription);
        record.setNotes(notes);

        if (!"COMPLETED".equalsIgnoreCase(appointment.getStatus())) {
            appointment.setStatus("COMPLETED");
            appointmentRepository.save(appointment);
        }

        return medicalRecordRepository.save(record);
    }
}
