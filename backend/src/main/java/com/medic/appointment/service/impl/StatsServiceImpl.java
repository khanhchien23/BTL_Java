package com.medic.appointment.service.impl;

import com.medic.appointment.repository.AppointmentRepository;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.PatientRepository;
import com.medic.appointment.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> response = new HashMap<>();

        long totalDoctors = doctorRepository.count();
        long totalPatients = patientRepository.count();
        long totalAppointments = appointmentRepository.count();

        response.put("totalDoctors", totalDoctors);
        response.put("totalPatients", totalPatients);
        response.put("totalAppointments", totalAppointments);

        List<Object[]> statsRaw = appointmentRepository.findMonthlyStats();
        List<Map<String, Object>> monthlyStats = new ArrayList<>();
        
        for (Object[] row : statsRaw) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("year", row[0]);
            stat.put("month", row[1]);
            stat.put("total", row[2]);
            monthlyStats.add(stat);
        }

        response.put("monthlyStats", monthlyStats);

        return response;
    }
}
