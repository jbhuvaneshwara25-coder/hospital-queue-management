package com.example.hospital.service;

import com.example.hospital.DTO.PatientHistoryResponse;
import com.example.hospital.DTO.RegistrationResponse;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Queue;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.QueueRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final QueueRepository queueRepository;
    private final QueueService queueService;

    public PatientService(
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            QueueRepository queueRepository,
            QueueService queueService) {

        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.queueRepository = queueRepository;
        this.queueService = queueService;
    }

    @Transactional
    public RegistrationResponse registerPatient(
            Long doctorId,
            Patient patient) {

        Doctor doctor =
                doctorRepository.findById(doctorId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Doctor not found"));

        patient.setDoctor(doctor);

        Patient savedPatient =
                patientRepository.save(patient);

        Queue queue =
                queueService.createQueue(
                        savedPatient.getId(),
                        doctorId
                );

        return new RegistrationResponse(
                savedPatient.getId(),
                savedPatient.getName(),
                doctor.getName(),
                queue.getQueueNumber(),
                "WAITING"
        );
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {

        return patientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Patient not found"));
    }

    public Page<PatientHistoryResponse> getTodayPatientHistory(
            Pageable pageable) {

        LocalDate today = LocalDate.now();

        Page<Queue> queues =
                queueRepository
                        .findByQueueDateOrderByQueueNumberAsc(
                                today,
                                pageable
                        );

        return queues.map(queue -> {

            Patient patient =
                    queue.getPatient();

            Doctor doctor =
                    queue.getDoctor();

            return new PatientHistoryResponse(
                    patient.getId(),
                    patient.getName(),
                    patient.getAge(),
                    patient.getMobile(),
                    doctor.getName(),
                    queue.getQueueNumber(),
                    queue.getStatus().name(),
                    queue.getRegisteredAt(),
                    queue.getCalledAt(),
                    queue.getCompletedAt()
            );
        });
    }
}