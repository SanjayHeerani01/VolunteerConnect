package com.alina.volunteer_backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String category;
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    // Required by JPA
    public Project() {}

    // ✅ This is what you're missing
    public Project(String title, String description, String category, Organization organization) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.organization = organization;
        this.createdAt = LocalDateTime.now();
    }

    // (Optional: Add Getters and Setters here)
}
