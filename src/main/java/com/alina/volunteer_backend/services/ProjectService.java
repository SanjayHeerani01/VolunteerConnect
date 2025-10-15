package com.alina.volunteer_backend.services;

import com.alina.volunteer_backend.dto.*;
import com.alina.volunteer_backend.entities.*;
import com.alina.volunteer_backend.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProjectService {
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private VolunteerRepository volunteerRepository;
    @Autowired
    private OrganizationRepository organizationRepository;
    @Autowired
    private SkillsRepository skillsRepository;
    @Autowired
    private JoinRequestRepository joinRequestRepository;

    // Get UnAssigned Projects
    public List<ProjectDTO> getAvailableProjects(Long volunteerId){
        return projectRepository.findAvailableProjectsForVolunteer(volunteerId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }


    //Get Completed projects for Volunteer
    public List<ProjectDTO> getCompletedProjects(Long volunteerId){
        Volunteer volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(()->new RuntimeException("Volunteer not found"));

        return projectRepository.findByAssignedVolunteerAndStatus(volunteer, ProjectStatus.COMPLETED)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
    //Get Reviews for Volunteer
    public List<ReviewDTO> getReviews(Long volunteerId){
        Volunteer volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(()->new RuntimeException("Volunteer not found"));

        return reviewRepository.findByProject_AssignedVolunteer(volunteer)
                .stream()
                .map(this::mapToReviewDTO)
                .toList();
    }
    //Create Projects (ORGANIZATION)
    @Transactional
    public void createProject(CreateProjectRequest request, Long organizationId){
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(()->new RuntimeException("Organization not found"));

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setOrganization(org);
        project.setStatus(ProjectStatus.ACTIVE);
        Set<Skill> skills = Set.copyOf(skillsRepository.findAllById(request.getSkillIds()));
        project.setSkills(skills);
        project.setCategory(request.getCategory());
        project.setLocation(request.getLocation());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setPerks(request.getPerks());
        project.setNumber_of_volunteer(request.getNumber_of_volunteer());

        if (request.getVolunteerId() != null){
            Volunteer volunteer = volunteerRepository.findById(request.getVolunteerId())
                    .orElseThrow(()->new RuntimeException("Volunteer not found"));
            project.setAssignedVolunteer(volunteer);
        }
        projectRepository.save(project);
    }
    // Mark Project as Completed
    public void markCompleted(Long projectId){
        Project project = projectRepository.findById(projectId)
                .orElseThrow(()->new RuntimeException("Project not found"));
        project.setStatus(ProjectStatus.COMPLETED);
        projectRepository.save(project);
    }
    // Add Reviews
    public void addReviews(CreateReviewRequest request){
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(()->new RuntimeException("Project not found"));
        Review review = new Review();
        review.setProject(project);
        review.setFeedback(request.getFeedback());
        review.setRating(request.getRating());

        reviewRepository.save(review);
    }
    // Mapping Helpers
    private ProjectDTO mapToDTO(Project p){
        ProjectDTO dto = new ProjectDTO();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setDescription(p.getDescription());
        dto.setOrganizationName(p.getOrganization().getName());
        dto.setStatus(p.getStatus().name());
        dto.setCategory(p.getCategory());
        dto.setLocation(p.getLocation());
        dto.setPerks(p.getPerks());
        dto.setSkills(p.getSkills());
        dto.setNumber_of_volunteer(p.getNumber_of_volunteer());
        dto.setStartDate(p.getStartDate());
        dto.setEndDate(p.getEndDate());

        return dto;
    }

    private ReviewDTO mapToReviewDTO(Review r) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(r.getId());
        dto.setFeedback(r.getFeedback());
        dto.setRating(r.getRating());
        dto.setProjectTitle(r.getProject().getTitle());
        return dto;
    }
}
