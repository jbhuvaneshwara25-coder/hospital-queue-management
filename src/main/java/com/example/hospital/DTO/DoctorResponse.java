package com.example.hospital.DTO;

public class DoctorResponse {

    private Long id;
    private String name;
    private String username;

    public DoctorResponse(
            Long id,
            String name,
            String username) {

        this.id = id;
        this.name = name;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }
}