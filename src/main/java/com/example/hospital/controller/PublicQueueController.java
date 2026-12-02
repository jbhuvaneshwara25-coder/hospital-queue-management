package com.example.hospital.controller;

import com.example.hospital.DTO.PublicQueueResponse;
import com.example.hospital.service.PublicQueueService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins="*")
public class PublicQueueController {

    private final PublicQueueService publicQueueService;

    public PublicQueueController(
            PublicQueueService publicQueueService) {

        this.publicQueueService = publicQueueService;
    }

    @GetMapping("/queue")
    public List<PublicQueueResponse> getPublicQueue() {

        return publicQueueService.getPublicQueue();
    }
}
