package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.Category;
import com.alina.volunteer_backend.entities.Skill;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProjectRequest {
    private String title;
    private String description;
    private Long volunteerId;
    private Set<Long> skillIds;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private int number_of_volunteer;
    private List<String> perks;
    private Category category;
}
