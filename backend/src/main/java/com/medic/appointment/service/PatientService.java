package com.medic.appointment.service;

import com.medic.appointment.model.Patient;
import java.util.Map;

public interface PatientService {
    Patient updatePatientProfile(Long id, Map<String, String> payload);
}
