package com.alina.volunteer_backend.dto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
public class OrganizationRegisterRequest {
    private String name;
    private String email;
    private String password;
    private boolean termsAccepted;
    private String phoneNumber;
    private String address;
    @Enumerated(EnumType.STRING)
    private String industry;
}

