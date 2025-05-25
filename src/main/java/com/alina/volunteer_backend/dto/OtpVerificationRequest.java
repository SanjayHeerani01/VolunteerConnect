package com.alina.volunteer_backend.dto;

import lombok.Data;

@Data
public class OtpVerificationRequest {

    private String email;
    private String otp;
    private int attempts;
}
