package com.example.hospital.DTO;


public class RegistrationResponse {

    private Long patientId;
    private String patientName;
    private String doctorName;
    private Integer queueNumber;
    private String status;

    public RegistrationResponse(
            Long patientId,
            String patientName,
            String doctorName,
            Integer queueNumber,
            String status) {

        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.queueNumber = queueNumber;
        this.status = status;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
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
}
