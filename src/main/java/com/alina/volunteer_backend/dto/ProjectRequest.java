package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.Organization;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProjectRequest {

    private String title;
    private String description;
    private String category;
    private LocalDateTime createdAt = LocalDateTime.now();

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "organization_id")
      private Long organizationId;
}
