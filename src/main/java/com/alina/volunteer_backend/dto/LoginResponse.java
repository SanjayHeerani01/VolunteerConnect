package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.Role;
import lombok.Getter;

@Getter
public class LoginResponse {
    private String token;

    public LoginResponse(String token, Role role) {
        this.token = token;
    }

    // Getter
}


