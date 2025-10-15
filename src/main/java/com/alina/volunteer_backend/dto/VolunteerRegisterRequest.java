package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.Skill;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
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

    private String imageName;
    private String imageType;
    @Lob
    private byte[] imageData;


    @Override
    public String toString() {
        return "VolunteerRegisterRequest{" +
                "email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", bio='" + bio + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                ", availability='" + availability + '\'' +
                ", skills=" + skills +
                '}';
    }
}

