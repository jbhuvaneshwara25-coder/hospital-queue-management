package com.example.hospital.service;

import com.example.hospital.DTO.PublicQueueResponse;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Queue;
import com.example.hospital.entity.QueueStatus;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.QueueRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PublicQueueService {

    private final DoctorRepository doctorRepository;
    private final QueueRepository queueRepository;

    public PublicQueueService(
            DoctorRepository doctorRepository,
            QueueRepository queueRepository) {

        this.doctorRepository = doctorRepository;
        this.queueRepository = queueRepository;
    }

    public List<PublicQueueResponse> getPublicQueue() {

        LocalDate today = LocalDate.now();

        List<Doctor> doctors =
                doctorRepository.findAll();

        List<PublicQueueResponse> response =
                new ArrayList<>();

        for (Doctor doctor : doctors) {

            List<Queue> calledQueues =
                    queueRepository
                            .findByDoctorIdAndQueueDateAndStatus(
                                    doctor.getId(),
                                    today,
                                    QueueStatus.CALLED
                            );

            Integer currentNumber = null;

            if (!calledQueues.isEmpty()) {

                currentNumber =
                        calledQueues
                                .get(0)
                                .getQueueNumber();
            }

            List<Queue> waitingQueues =
                    queueRepository
                            .findByDoctorIdAndQueueDateAndStatus(
                                    doctor.getId(),
                                    today,
                                    QueueStatus.WAITING
                            );

            List<Integer> nextNumbers =
                    waitingQueues
                            .stream()
                            .sorted(
                                    Comparator.comparing(
                                            Queue::getQueueNumber
                                    )
                            )
                            .limit(3)
                            .map(Queue::getQueueNumber)
                            .toList();

            response.add(
                    new PublicQueueResponse(
                            doctor.getName(),
                            currentNumber,
                            nextNumbers
                    )
            );
        }

        return response;
    }
}