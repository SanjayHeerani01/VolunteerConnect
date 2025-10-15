package com.alina.volunteer_backend.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Organization {
    @Id
    private Long id;

    private String name;
    private String phoneNumber;
    private String address;

    private String industry;

    @OneToOne
    @MapsId
    @JsonBackReference("No-Special")
    private Users user;

    @ManyToMany(mappedBy = "organizations")
//    @JsonManagedReference("Organization-Volunteer")
    private Set<Volunteer> volunteers = new HashSet<>();


    @OneToMany(mappedBy = "organization")
    @JsonManagedReference("Something-new")
    private List<Project> projects;
}
