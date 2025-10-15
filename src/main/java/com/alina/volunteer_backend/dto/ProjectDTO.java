package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.Category;
import com.alina.volunteer_backend.entities.Skill;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDTO {
    private Long id;

    private String title;
    private String description;
    private String OrganizationName;
    private String status;
    private Category category;
    private Set<Skill> skills;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private int number_of_volunteer;
    private List<String> perks;
}
