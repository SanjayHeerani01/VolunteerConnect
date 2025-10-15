package com.alina.volunteer_backend.entities;

import com.alina.volunteer_backend.entities.Users;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Volunteer {
    @Id
    private Long id;

    private String firstName;
    private String lastName;
    private String bio;
    private int totalHoursVolunteered;
    private int totalCompletedProjects;

    @ManyToMany
    @JoinTable(
            name = "volunteer_organization",
            joinColumns = @JoinColumn(name = "volunteer_id"),
            inverseJoinColumns = @JoinColumn(name = "organization_id")
    )
//    @JsonBackReference("Organization-Volunteer")
    private Set<Organization> organizations = new HashSet<>();


    @ElementCollection
    private List<String> skills;
    private String expertise;
    private String availability;
    private String phoneNumber;
    private String address;
    private boolean termsAccepted;
    @CreationTimestamp
    private LocalDateTime joinDate;

    private String imageName;
    private String imageType;
    @Lob
    private byte[] imageData;


    @OneToOne
    @MapsId
    @JsonBackReference
    private Users user;

    @OneToMany(mappedBy = "assignedVolunteer")
    @JsonManagedReference("joinRequests")
    private List<Project> projects;
//    private String experience;


}
