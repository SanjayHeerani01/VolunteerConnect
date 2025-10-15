package com.alina.volunteer_backend.controller;

import com.alina.volunteer_backend.dto.*;
import com.alina.volunteer_backend.entities.*;
import com.alina.volunteer_backend.repositories.JoinRequestRepository;
import com.alina.volunteer_backend.repositories.OrganizationRepository;
import com.alina.volunteer_backend.repositories.ProjectRepository;
import com.alina.volunteer_backend.repositories.UserRepository;
import com.alina.volunteer_backend.services.JoinRequestService;
import com.alina.volunteer_backend.services.JwtService;
import com.alina.volunteer_backend.services.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    @Autowired
    private ProjectService projectService;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JoinRequestService joinRequestService;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private OrganizationRepository organizationRepository;
    @Autowired
    private JoinRequestRepository joinRequestRepository;

    // Helper to get current user ID
    private Long getUserFromToken(String token){
        String email = jwtService.extractEmail(token.replace("Bearer ", "")); //remove Bearer
        return userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("User not found"))
                .getId();
    }
    //Volunteer Endpoint
//    @GetMapping("/available")
//    public List<ProjectDTO> getAvailableProjects(){
//        return projectService.getAvailableProjects();
//    }
    @GetMapping("/available")
    public List<ProjectDTO> getAvailableProjects(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        Long volunteerId = getUserFromToken(authHeader);
        return projectService.getAvailableProjects(volunteerId);
    }
    @GetMapping("/completed")
    public List<ProjectDTO> getCompletedProjects(@RequestHeader("Authorization") String token){
        Long volunteerId = getUserFromToken(token);
        return projectService.getCompletedProjects(volunteerId);
    }
    @GetMapping("/reviews")
    public List<ReviewDTO> getReviews(@RequestHeader("Authorization") String token){
        Long volunteerId = getUserFromToken(token);
        return projectService.getReviews(volunteerId);
    }
    // Organization Endpoint
    @PostMapping("/create")
    public ResponseEntity<?> createProject(@RequestBody CreateProjectRequest request, @RequestHeader("Authorization") String token){
        Long organizationId = getUserFromToken(token);
        projectService.createProject(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body("PROJECT CREATED SUCCESSFULLY");
    }
    // volunteer requests to join a project
    @PostMapping("/send")
    public ResponseEntity<?> sendRequest(@RequestBody JoinProjectRequestDTO dto, @RequestHeader("Authorization") String token){
        Long volunteerId = getUserFromToken(token);
        JoinRequest existingOrNew = joinRequestService.requestToJoin(volunteerId, dto.getProjectId());

        return ResponseEntity.ok(existingOrNew);
    }
    // Organization approves or reject requests
//    @PreAuthorize("hasRole('ORGANIZATION')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<JoinRequest> approveRequest(@PathVariable Long id, @RequestHeader("Authorization")String token){
        Long orgId = getUserFromToken(token);
        JoinRequest request = joinRequestService.approveRequest(id, orgId);
        return ResponseEntity.ok(request);
    }
    @PutMapping("/{id}/reject")
    public ResponseEntity<JoinRequest> rejectRequest(@PathVariable Long id, @RequestHeader("Authorization")String token){
        Long orgId = getUserFromToken(token);
        JoinRequest request = joinRequestService.rejectRequest(id, orgId);
        return ResponseEntity.ok(request);
    }
    @GetMapping("/organization-projects")
    public List<Project> getOrganizationProjects(@RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");
        Long organizationId = getUserFromToken(jwtToken);
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found!"));

        return projectRepository.findByOrganizationId(organization.getId());
    }
//    @GetMapping("/requests")
//    public List<JoinProjectRequestDTO> getAllRequests(){
//        return joinRequestService.getAllVolunteerRequests();
//    }
    @GetMapping("/requests")
    public ResponseEntity<List<JoinProjectRequestDTO>> getOrganizationRequests(@RequestHeader("Authorization")String token) {
        // Extract organizationId from JWT
        Long organizationId = getUserFromToken(token);// Assuming userId = orgId for organizations

        List<JoinProjectRequestDTO> requests = joinRequestService.getAllVolunteerRequests(organizationId);
        return ResponseEntity.ok(requests);
    }
    @GetMapping("/approved")
    public ResponseEntity<List<JoinProjectRequestDTO>> approvedProjects(@RequestHeader("Authorization")String token){
        Long orgId = getUserFromToken(token);
        System.out.println(orgId);
        List<JoinProjectRequestDTO> approved = joinRequestService.getApprovedProjects(orgId);
        return ResponseEntity.ok(approved);
    }
    @GetMapping("/project-status")
    public ResponseEntity<List<JoinProjectRequestDTO>> getApplicationByStatus(
            @RequestParam(required = false)RequestStatus status, @RequestHeader("Authorization")String token){
        Long volunteerId = getUserFromToken(token);
        List<JoinProjectRequestDTO> application = joinRequestService.getApplicationsByVolunteer(volunteerId, status);
        return ResponseEntity.ok(application);
    }
    @DeleteMapping("/withdraw/{applicationId}")
    public ResponseEntity<Void> withdrawApplication(@PathVariable Long applicationId,
                                                    @RequestHeader("Authorization")String token) throws AccessDeniedException {
        Long volunteerId = getUserFromToken(token);
        joinRequestService.withdrawApplication(volunteerId, applicationId);
        return ResponseEntity.noContent().build();
    }
//    @GetMapping("/rejected")
//    public List<JoinProjectRequestDTO> rejectedProjects(){
//        return joinRequestService.getRejectedProjects();
//    }
}
