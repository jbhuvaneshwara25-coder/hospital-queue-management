package com.example.hospital.controller;

import com.example.hospital.DTO.PatientHistoryResponse;
import com.example.hospital.DTO.PatientRequest;
import com.example.hospital.DTO.RegistrationResponse;
import com.example.hospital.entity.Patient;
import com.example.hospital.service.PatientService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins="*")
public class PatientController {

    private final PatientService patientService;

    public PatientController(
            PatientService patientService) {

        this.patientService = patientService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse registerPatient(
            @Valid @RequestBody PatientRequest request) {

        Patient patient = new Patient();

        patient.setName(request.getName());
        patient.setAge(request.getAge());
        patient.setMobile(request.getMobile());

        return patientService.registerPatient(
                request.getDoctorId(),
                patient
        );
    }

    @GetMapping("/history")
    public Page<PatientHistoryResponse> getTodayPatientHistory(
            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        return patientService.getTodayPatientHistory(
                pageable
        );
    }
}