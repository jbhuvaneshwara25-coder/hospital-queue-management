package com.example.hospital.DTO;

import java.util.List;

public class PublicQueueResponse {

    private String doctorName;
    private Integer currentNumber;
    private List<Integer> nextNumbers;

    public PublicQueueResponse(
            String doctorName,
            Integer currentNumber,
            List<Integer> nextNumbers) {

        this.doctorName = doctorName;
        this.currentNumber = currentNumber;
        this.nextNumbers = nextNumbers;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public Integer getCurrentNumber() {
        return currentNumber;
    }

    public List<Integer> getNextNumbers() {
        return nextNumbers;
    }
}