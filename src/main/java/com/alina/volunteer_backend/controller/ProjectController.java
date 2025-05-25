package com.alina.volunteer_backend.controller;

import com.alina.volunteer_backend.dto.ProjectRequest;
import com.alina.volunteer_backend.entities.Organization;
import com.alina.volunteer_backend.entities.Project;
import com.alina.volunteer_backend.repositories.OrganizationRepository;
import com.alina.volunteer_backend.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/project")
@RequiredArgsConstructor
public class ProjectController {

    @Autowired
    private OrganizationRepository orgRepo;

    @Autowired
    private ProjectRepository projectRepo;

    @PostMapping
    public ResponseEntity<?> createProject(@RequestBody ProjectRequest request){
        Organization org = orgRepo.findById(request.getOrganizationId()).orElseThrow(()->
                new RuntimeException("Organization not found"));

        Project project = new Project(
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                org
        );
        projectRepo.save(project);
        return ResponseEntity.ok("Project created");
    }
}
