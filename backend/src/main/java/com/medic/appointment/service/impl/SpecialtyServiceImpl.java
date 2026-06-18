package com.medic.appointment.service.impl;

import com.medic.appointment.model.Specialty;
import com.medic.appointment.repository.SpecialtyRepository;
import com.medic.appointment.service.SpecialtyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SpecialtyServiceImpl implements SpecialtyService {

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Override
    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    @Override
    public Optional<Specialty> getSpecialtyById(Long id) {
        return specialtyRepository.findById(id);
    }

    @Override
    public Specialty createSpecialty(Specialty specialty) {
        return specialtyRepository.save(specialty);
    }

    @Override
    public Optional<Specialty> updateSpecialty(Long id, Specialty specialtyDetails) {
        return specialtyRepository.findById(id)
                .map(specialty -> {
                    specialty.setName(specialtyDetails.getName());
                    specialty.setDescription(specialtyDetails.getDescription());
                    specialty.setIcon(specialtyDetails.getIcon());
                    return specialtyRepository.save(specialty);
                });
    }

    @Override
    public boolean deleteSpecialty(Long id) {
        return specialtyRepository.findById(id)
                .map(specialty -> {
                    specialtyRepository.delete(specialty);
                    return true;
                })
                .orElse(false);
    }
}
