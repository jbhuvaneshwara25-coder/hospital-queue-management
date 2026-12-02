package com.example.hospital.service;

import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.User;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(
            DoctorRepository doctorRepository,
            UserRepository userRepository) {

        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    public Doctor getDoctorByUsername(String username) {

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));

        return doctorRepository.findAll()
                .stream()
                .filter(doctor ->
                        doctor.getUser()
                                .getId()
                                .equals(user.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Doctor not found"
                        ));
    }
}