package com.alina.volunteer_backend.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Data
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    @JsonBackReference("Something-new")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "volunteer_id")
    @JsonBackReference("joinRequests")
    private Volunteer assignedVolunteer;

    public Project() {}

    @OneToOne(mappedBy = "project", cascade = CascadeType.ALL)
    @JsonBackReference("Hello")
    private Review review;

    @Enumerated(EnumType.STRING)
    private Category category;

    @ManyToMany
    @JoinTable(
            name ="project_skill",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @JsonBackReference("Skills")
    private Set<Skill> skills;

    private String location;

    private LocalDate startDate;
    private LocalDate endDate;

    private int number_of_volunteer;

    @ElementCollection
    private List<String> perks;

}
