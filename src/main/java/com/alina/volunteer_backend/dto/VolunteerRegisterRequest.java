package com.alina.volunteer_backend.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class VolunteerRegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String bio;
    private boolean termsAccepted;
    private int totalHoursVolunteered;
    private int totalCompletedProjects;
    private String phoneNumber;
    private String address;
    private String expertise;
    private String availability;
    private List<String> skills;
    private LocalDateTime registrationDate;

}

