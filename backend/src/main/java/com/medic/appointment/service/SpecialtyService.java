package com.medic.appointment.service;

import com.medic.appointment.model.Specialty;
import java.util.List;
import java.util.Optional;

public interface SpecialtyService {
    List<Specialty> getAllSpecialties();
    Optional<Specialty> getSpecialtyById(Long id);
    Specialty createSpecialty(Specialty specialty);
    Optional<Specialty> updateSpecialty(Long id, Specialty specialtyDetails);
    boolean deleteSpecialty(Long id);
}
