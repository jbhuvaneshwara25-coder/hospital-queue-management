package com.example.hospital.config;

import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.QueueCounter;
import com.example.hospital.entity.User;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.QueueCounterRepository;
import com.example.hospital.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createDefaultUsers(
            UserRepository userRepository,
            DoctorRepository doctorRepository,
            QueueCounterRepository queueCounterRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // FRONT DESK
            if (userRepository
                    .findByUsername("frontdesk")
                    .isEmpty()) {

                User frontDesk = new User();

                frontDesk.setUsername("frontdesk");
                frontDesk.setPassword(
                        passwordEncoder.encode("front123"));
                frontDesk.setRole("FRONT_DESK");

                userRepository.save(frontDesk);
            }

            // DOCTOR 1
            if (userRepository
                    .findByUsername("doctor1")
                    .isEmpty()) {

                User doctorUser = new User();

                doctorUser.setUsername("doctor1");
                doctorUser.setPassword(
                        passwordEncoder.encode("doctor123"));
                doctorUser.setRole("DOCTOR");

                User savedDoctorUser =
                        userRepository.save(doctorUser);

                Doctor doctor = new Doctor();

                doctor.setName("Dr. Kumar");
                doctor.setUser(savedDoctorUser);

                doctorRepository.save(doctor);
            }

            // DOCTOR 2
            if (userRepository
                    .findByUsername("doctor2")
                    .isEmpty()) {

                User doctorUser = new User();

                doctorUser.setUsername("doctor2");
                doctorUser.setPassword(
                        passwordEncoder.encode("doctor123"));
                doctorUser.setRole("DOCTOR");

                User savedDoctorUser =
                        userRepository.save(doctorUser);

                Doctor doctor = new Doctor();

                doctor.setName("Dr. Priya");
                doctor.setUser(savedDoctorUser);

                doctorRepository.save(doctor);
            }

            // CREATE TODAY'S COUNTER FOR EACH DOCTOR
            LocalDate today = LocalDate.now();

            doctorRepository.findAll()
                    .forEach(doctor -> {

                        boolean exists =
                                queueCounterRepository
                                        .existsByDoctorIdAndQueueDate(
                                                doctor.getId(),
                                                today
                                        );

                        if (!exists) {

                            QueueCounter counter =
                                    new QueueCounter();

                            counter.setDoctor(doctor);
                            counter.setQueueDate(today);
                            counter.setLastNumber(0);

                            queueCounterRepository.save(counter);
                        }
                    });
        };
    }
}