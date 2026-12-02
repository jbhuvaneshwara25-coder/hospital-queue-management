package com.example.hospital.controller;

import com.example.hospital.DTO.DoctorResponse;
import com.example.hospital.entity.Doctor;
import com.example.hospital.service.DoctorService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins="*")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DoctorResponse> getAllDoctors() {

        return doctorService.getAllDoctors()
                .stream()
                .map(doctor ->
                        new DoctorResponse(
                                doctor.getId(),
                                doctor.getName(),
                                doctor.getUser().getUsername()
                        ))
                .toList();
    }
}