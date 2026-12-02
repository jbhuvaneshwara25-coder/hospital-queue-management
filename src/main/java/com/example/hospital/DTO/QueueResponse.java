package com.example.hospital.DTO;

import java.time.LocalDateTime;

public class QueueResponse {

    private Long queueId;
    private Integer queueNumber;

    private Long patientId;
    private String patientName;
    private int age;
    private String mobile;

    private String doctorName;

    private String status;

    private LocalDateTime registeredAt;
    private LocalDateTime calledAt;
    private LocalDateTime completedAt;

    public QueueResponse(
            Long queueId,
            Integer queueNumber,
            Long patientId,
            String patientName,
            int age,
            String mobile,
            String doctorName,
            String status,
            LocalDateTime registeredAt,
            LocalDateTime calledAt,
            LocalDateTime completedAt) {

        this.queueId = queueId;
        this.queueNumber = queueNumber;
        this.patientId = patientId;
        this.patientName = patientName;
        this.age = age;
        this.mobile = mobile;
        this.doctorName = doctorName;
        this.status = status;
        this.registeredAt = registeredAt;
        this.calledAt = calledAt;
        this.completedAt = completedAt;
    }

    public Long getQueueId() {
        return queueId;
    }

    public Integer getQueueNumber() {
        return queueNumber;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public int getAge() {
        return age;
    }

    public String getMobile() {
        return mobile;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getCalledAt() {
        return calledAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
