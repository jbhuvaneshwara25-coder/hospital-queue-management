package com.example.hospital.repository;

import com.example.hospital.entity.Queue;
import com.example.hospital.entity.QueueStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QueueRepository
        extends JpaRepository<Queue, Long> {

    List<Queue> findByDoctorIdAndQueueDateAndStatus(
            Long doctorId,
            LocalDate queueDate,
            QueueStatus status
    );

    Optional<Queue>
    findFirstByDoctorIdAndQueueDateAndStatusOrderByQueueNumberAsc(
            Long doctorId,
            LocalDate queueDate,
            QueueStatus status
    );

    List<Queue> findByDoctorIdAndQueueDateAndStatusInOrderByQueueNumberAsc(
            Long doctorId,
            LocalDate queueDate,
            List<QueueStatus> statuses
    );


    Optional<Queue>
    findTopByDoctorIdAndQueueDateOrderByQueueNumberDesc(
            Long doctorId,
            LocalDate queueDate
    );

    Page<Queue> findByQueueDateOrderByQueueNumberAsc(
            LocalDate queueDate,
            Pageable pageable
    );
}