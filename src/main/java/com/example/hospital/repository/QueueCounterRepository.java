package com.example.hospital.repository;

import com.example.hospital.entity.QueueCounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Optional;

public interface QueueCounterRepository
        extends JpaRepository<QueueCounter, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<QueueCounter> findByDoctorIdAndQueueDate(
            Long doctorId,
            LocalDate queueDate
    );

    boolean existsByDoctorIdAndQueueDate(
            Long doctorId,
            LocalDate queueDate
    );
}