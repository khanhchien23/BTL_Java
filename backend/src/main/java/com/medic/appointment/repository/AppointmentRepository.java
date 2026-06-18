package com.medic.appointment.repository;

import com.medic.appointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findAllByOrderByIdDesc();
    List<Appointment> findByDoctorRelationIdOrderByIdDesc(Long doctorId);

    @org.springframework.data.jpa.repository.Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId OR (a.patientEmail = :email AND a.patientEmail != '') OR (a.patientPhone = :phone AND a.patientPhone != '') ORDER BY a.id DESC")
    List<Appointment> findByPatientIdOrEmailOrPhoneOrderByIdDesc(@org.springframework.data.repository.query.Param("patientId") Long patientId, @org.springframework.data.repository.query.Param("email") String email, @org.springframework.data.repository.query.Param("phone") String phone);

    @org.springframework.data.jpa.repository.Query("SELECT a.appointmentTime FROM Appointment a WHERE a.doctorRelation.id = :doctorId AND a.appointmentDate = :date AND a.status != 'CANCELLED'")
    List<String> findBookedTimesByDoctorAndDate(@org.springframework.data.repository.query.Param("doctorId") Long doctorId, @org.springframework.data.repository.query.Param("date") java.time.LocalDate date);

    @org.springframework.data.jpa.repository.Query("SELECT YEAR(a.appointmentDate), MONTH(a.appointmentDate), COUNT(a) FROM Appointment a GROUP BY YEAR(a.appointmentDate), MONTH(a.appointmentDate) ORDER BY YEAR(a.appointmentDate) ASC, MONTH(a.appointmentDate) ASC")
    List<Object[]> findMonthlyStats();
}
