
package com.example.hospital.service;

import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Queue;
import com.example.hospital.entity.QueueCounter;
import com.example.hospital.entity.QueueStatus;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.QueueCounterRepository;
import com.example.hospital.repository.QueueRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class QueueService {

    private final QueueRepository queueRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final QueueCounterRepository queueCounterRepository;

    public QueueService(
            QueueRepository queueRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            QueueCounterRepository queueCounterRepository) {

        this.queueRepository = queueRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.queueCounterRepository = queueCounterRepository;
    }

    @Transactional
    public Queue createQueue(Long patientId, Long doctorId) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        LocalDate today = LocalDate.now();

        QueueCounter counter = queueCounterRepository
                .findByDoctorIdAndQueueDate(doctorId, today)
                .orElseGet(() -> {
                    QueueCounter newCounter = new QueueCounter();
                    newCounter.setDoctor(doctor);
                    newCounter.setQueueDate(today);
                    newCounter.setLastNumber(0);

                    return queueCounterRepository.saveAndFlush(newCounter);
                });

        int nextNumber = counter.getLastNumber() + 1;

        counter.setLastNumber(nextNumber);
        queueCounterRepository.save(counter);

        Queue queue = new Queue();

        queue.setPatient(patient);
        queue.setDoctor(doctor);
        queue.setQueueNumber(nextNumber);
        queue.setQueueDate(today);
        queue.setStatus(QueueStatus.WAITING);
        queue.setRegisteredAt(LocalDateTime.now());

        return queueRepository.save(queue);
    }

    // Returns both WAITING and CALLED patients
    public List<Queue> getDoctorQueue(String username) {

        Doctor doctor = getDoctorFromUsername(username);

        return queueRepository
                .findByDoctorIdAndQueueDateAndStatusInOrderByQueueNumberAsc(
                        doctor.getId(),
                        LocalDate.now(),
                        List.of(
                                QueueStatus.WAITING,
                                QueueStatus.CALLED
                        )
                );
    }

    @Transactional
    public Queue callNextPatient(String username) {

        Doctor doctor = getDoctorFromUsername(username);

        boolean currentPatientExists = queueRepository
                .findByDoctorIdAndQueueDateAndStatus(
                        doctor.getId(),
                        LocalDate.now(),
                        QueueStatus.CALLED
                )
                .stream()
                .findFirst()
                .isPresent();

        if (currentPatientExists) {
            throw new RuntimeException(
                    "Complete the current patient before calling next");
        }

        Queue queue = queueRepository
                .findFirstByDoctorIdAndQueueDateAndStatusOrderByQueueNumberAsc(
                        doctor.getId(),
                        LocalDate.now(),
                        QueueStatus.WAITING
                )
                .orElseThrow(() ->
                        new RuntimeException("No waiting patient"));

        queue.setStatus(QueueStatus.CALLED);
        queue.setCalledAt(LocalDateTime.now());

        return queueRepository.save(queue);
    }

    @Transactional
    public Queue completeQueue(Long queueId, String username) {

        Doctor doctor = getDoctorFromUsername(username);

        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() ->
                        new RuntimeException("Queue not found"));

        if (!queue.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException(
                    "You cannot complete another doctor's queue");
        }

        if (queue.getStatus() != QueueStatus.CALLED) {
            throw new RuntimeException(
                    "Only the currently called patient can be completed");
        }

        queue.setStatus(QueueStatus.DONE);
        queue.setCompletedAt(LocalDateTime.now());

        return queueRepository.save(queue);
    }

    private Doctor getDoctorFromUsername(String username) {

        return doctorRepository.findAll()
                .stream()
                .filter(doctor ->
                        doctor.getUser()
                                .getUsername()
                                .equals(username))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));
    }
}
