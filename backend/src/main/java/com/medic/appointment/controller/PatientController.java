package com.medic.appointment.controller;

import com.medic.appointment.model.Patient;
import com.medic.appointment.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatientProfile(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            Patient updatedPatient = patientService.updatePatientProfile(id, payload);
            return ResponseEntity.ok(updatedPatient);
        } catch (IllegalArgumentException e) {
            if ("Patient not found".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
