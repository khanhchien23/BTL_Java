package com.medic.appointment.repository;

import com.medic.appointment.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @Query("SELECT d FROM Doctor d WHERE " +
           "(:keyword IS NULL OR LOWER(d.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.specialtyRelation.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:specialtyId IS NULL OR d.specialtyRelation.id = :specialtyId)")
    List<Doctor> searchDoctors(@Param("keyword") String keyword, @Param("specialtyId") Long specialtyId);
    
    java.util.Optional<Doctor> findByEmail(String email);
}
