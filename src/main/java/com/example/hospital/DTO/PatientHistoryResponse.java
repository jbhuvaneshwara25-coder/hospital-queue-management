package com.example.hospital.DTO;



import java.time.LocalDateTime;

public class PatientHistoryResponse {

    private Long patientId;
    private String patientName;
    private int age;
    private String mobile;

    private String doctorName;

    private Integer queueNumber;
    private String status;

    private LocalDateTime registeredAt;
    private LocalDateTime calledAt;
    private LocalDateTime completedAt;

    public PatientHistoryResponse(
            Long patientId,
            String patientName,
            int age,
            String mobile,
            String doctorName,
            Integer queueNumber,
            String status,
            LocalDateTime registeredAt,
            LocalDateTime calledAt,
            LocalDateTime completedAt) {

        this.patientId = patientId;
        this.patientName = patientName;
        this.age = age;
        this.mobile = mobile;
        this.doctorName = doctorName;
        this.queueNumber = queueNumber;
        this.status = status;
        this.registeredAt = registeredAt;
        this.calledAt = calledAt;
        this.completedAt = completedAt;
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

    public Integer getQueueNumber() {
        return queueNumber;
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
