package com.medic.appointment.service;

import com.medic.appointment.model.MedicalRecord;
import java.util.Map;
import java.util.Optional;

public interface MedicalRecordService {
    Optional<MedicalRecord> getByAppointmentId(Long appointmentId);
    MedicalRecord saveOrUpdateMedicalRecord(Long appointmentId, Map<String, String> payload);
}
