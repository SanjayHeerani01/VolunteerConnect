package com.alina.volunteer_backend.entities;

import com.alina.volunteer_backend.entities.Users;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Volunteer {
    @Id
    private Long id;

    private String firstName;
    private String lastName;
    private String bio;
    private int totalHoursVolunteered;
    private int totalCompletedProjects;

//    @OneToMany(mappedBy = "volunteer", cascade = CascadeType.ALL, orphanRemoval = true)
    @ElementCollection
    private List<String> skills;
    private String expertise;
    private String availability;
    private String phoneNumber;
    private String address;
    private LocalDateTime registrationDate;


    @OneToOne
    @MapsId
    @JsonBackReference
    private Users user;
}
