package com.medic.appointment.controller;

import com.medic.appointment.model.MedicalRecord;
import com.medic.appointment.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/medical-records")
@CrossOrigin(origins = "*")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<MedicalRecord> getByAppointmentId(@PathVariable Long appointmentId) {
        return medicalRecordService.getByAppointmentId(appointmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> saveOrUpdateMedicalRecord(@PathVariable Long appointmentId, @RequestBody Map<String, String> payload) {
        try {
            MedicalRecord record = medicalRecordService.saveOrUpdateMedicalRecord(appointmentId, payload);
            return ResponseEntity.ok(record);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
