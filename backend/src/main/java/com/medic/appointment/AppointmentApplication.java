package com.medic.appointment;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.medic.appointment.model.Admin;
import com.medic.appointment.model.Doctor;
import com.medic.appointment.model.Specialty;
import com.medic.appointment.repository.AdminRepository;
import com.medic.appointment.repository.DoctorRepository;
import com.medic.appointment.repository.SpecialtyRepository;

@SpringBootApplication
public class AppointmentApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppointmentApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(AdminRepository adminRepository, DoctorRepository doctorRepository, SpecialtyRepository specialtyRepository) {
        return args -> {
            if (adminRepository.findByEmail("admin@medicare.com").isEmpty()) {
                Admin admin = new Admin();
                admin.setFullName("Medicare Admin");
                admin.setEmail("admin@medicare.com");
                admin.setPassword("admin123");
                admin.setPhone("0911223344");
                adminRepository.save(admin);
                System.out.println("Seeded admin user: admin@medicare.com / admin123");
            }

            if (doctorRepository.findByEmail("doctor@medicare.com").isEmpty()) {
                Specialty specialty = new Specialty();
                if (specialtyRepository.count() == 0) {
                    specialty.setName("Khoa Nội");
                    specialty.setIcon("khoa-noi.jpg");
                    specialty = specialtyRepository.save(specialty);
                } else {
                    specialty = specialtyRepository.findAll().get(0);
                }

                Doctor doctor = new Doctor("BS. Thủy Tiên", specialty, "0988776655", "10 năm", "doctor.jpg", "Thứ 2 - Thứ 6", true, "doctor@medicare.com", "doctor123");
                doctorRepository.save(doctor);
                System.out.println("Seeded doctor user: doctor@medicare.com / doctor123");
            }
        };
    }
}
