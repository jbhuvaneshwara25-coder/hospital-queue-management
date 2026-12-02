
package com.example.hospital.controller;

import com.example.hospital.DTO.QueueResponse;
import com.example.hospital.entity.Queue;
import com.example.hospital.service.QueueService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queues")
@CrossOrigin(origins="*")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping("/my-queue")
    public List<QueueResponse> getMyQueue(
            Authentication authentication) {

        String username = authentication.getName();

        return queueService.getDoctorQueue(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/call-next")
    public QueueResponse callNextPatient(
            Authentication authentication) {

        String username = authentication.getName();

        Queue queue = queueService.callNextPatient(username);

        return toResponse(queue);
    }

    @PostMapping("/{queueId}/done")
    public QueueResponse completeQueue(
            @PathVariable Long queueId,
            Authentication authentication) {

        String username = authentication.getName();

        Queue queue = queueService.completeQueue(
                queueId,
                username
        );

        return toResponse(queue);
    }

    private QueueResponse toResponse(Queue queue) {

        return new QueueResponse(
                queue.getId(),
                queue.getQueueNumber(),

                queue.getPatient().getId(),
                queue.getPatient().getName(),
                queue.getPatient().getAge(),
                queue.getPatient().getMobile(),

                queue.getDoctor().getName(),

                queue.getStatus().name(),

                queue.getRegisteredAt(),
                queue.getCalledAt(),
                queue.getCompletedAt()
        );
    }
}
