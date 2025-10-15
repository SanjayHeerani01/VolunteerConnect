package com.alina.volunteer_backend.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String feedback;
    private int rating;

    @OneToOne
    @JoinColumn(name = "project_id")
    @JsonBackReference("Hello")
    private Project project;
}
