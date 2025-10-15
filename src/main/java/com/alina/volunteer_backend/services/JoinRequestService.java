package com.alina.volunteer_backend.services;

import com.alina.volunteer_backend.dto.JoinProjectRequestDTO;
import com.alina.volunteer_backend.entities.*;
import com.alina.volunteer_backend.repositories.JoinRequestRepository;
import com.alina.volunteer_backend.repositories.ProjectRepository;
import com.alina.volunteer_backend.repositories.VolunteerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JoinRequestService {
    @Autowired
    private JoinRequestRepository joinRequestRepository;
    @Autowired
    private VolunteerRepository volunteerRepository;
    @Autowired
    private ProjectRepository projectRepository;


    public JoinRequest requestToJoin(Long volunteerId, Long projectId) {
        Optional<JoinRequest> existing = joinRequestRepository.findByVolunteerIdAndProjectId(volunteerId, projectId);

        if (existing.isPresent()) {
            // return same request instead of creating new one
            return existing.get();
        }

        // else create new one
        Volunteer volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(() -> new RuntimeException("Volunteer not found"));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        JoinRequest joinRequest = new JoinRequest();
        joinRequest.setVolunteer(volunteer);
        joinRequest.setProject(project);
        joinRequest.setStatus(RequestStatus.PENDING);
        joinRequest.setRequestDate(LocalDateTime.now());

        return joinRequestRepository.save(joinRequest);
    }

    private JoinProjectRequestDTO maPDto(JoinRequest J) {
        JoinProjectRequestDTO dto = new JoinProjectRequestDTO();
        dto.setProjectId(J.getId());
        dto.setVolunteer(J.getVolunteer());
        dto.setProject(J.getProject());
        dto.setRequestDate(J.getRequestDate());
        dto.setStatus(J.getProject().getStatus());
        return dto;
    }

    private JoinProjectRequestDTO mapToDTO(JoinRequest J) {
        JoinProjectRequestDTO dto = new JoinProjectRequestDTO();
        dto.setStatus(J.getProject().getStatus());
        dto.setVolunteer(J.getVolunteer());
        dto.setRequestDate(J.getRequestDate());
        dto.setProjectId(J.getId());
        dto.setProject(J.getProject());
        return dto;
    }
    private JoinProjectRequestDTO maPtoDto(JoinRequest J){
        JoinProjectRequestDTO dto = new JoinProjectRequestDTO();
        dto.setRequestDate(J.getRequestDate());
        dto.setStatus(ProjectStatus.APPROVED);
        dto.setProject(J.getProject());
        return dto;
    }

    public List<JoinProjectRequestDTO> getAllVolunteerRequests(Long organizationId) {
        List<Project> orgProjects = projectRepository.findByOrganizationId(organizationId);
        List<Long> projectIds = orgProjects.stream()
                .map(Project::getId)
                .collect(Collectors.toList());
        List<JoinRequest> requests = joinRequestRepository.findByProjectIdIn(projectIds);
        return requests.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public JoinRequest rejectRequest(Long requestId, Long orgId) {
        JoinRequest request = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getProject().getOrganization().getId().equals(orgId)) {
            throw new RuntimeException("Unauthorized action");
        }
        request.setStatus(RequestStatus.REJECTED);
        return joinRequestRepository.save(request);
    }

    public JoinRequest approveRequest(Long requestId, Long orgId) {
        JoinRequest request = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getProject().getOrganization().getId().equals(orgId)) {
            throw new RuntimeException("Unauthorized action");
        }
        request.setStatus(RequestStatus.APPROVED);
        return joinRequestRepository.save(request);
    }

    public List<JoinProjectRequestDTO> getApprovedProjects(Long orgId) {
        return joinRequestRepository.findAllVolunteerRequestsByStatus(RequestStatus.APPROVED)
                .stream()
                .map(this::maPDto)
                .toList();
    }

    public List<JoinProjectRequestDTO> getApplicationsByVolunteer(Long volunteerId, RequestStatus status) {
        List<JoinRequest> applications;
        if(status != null){
            applications = joinRequestRepository.findByVolunteerIdAndStatus(volunteerId, status);
        }
        else{
            applications = joinRequestRepository.findByVolunteerId(volunteerId);
        }
        return applications
                .stream()
                .map(this::maPtoDto)
                .toList();
    }

    public void withdrawApplication(Long volunteerId, Long applicationId) throws AccessDeniedException {
        JoinRequest application = joinRequestRepository.findById(applicationId)
                .orElseThrow(()->new RuntimeException("Application not found"));
        if(!application.getId().equals(volunteerId)){
            throw new AccessDeniedException("You can not withdraw this application");
        }
        application.setStatus(RequestStatus.valueOf("WITHDRAW"));
        joinRequestRepository.save(application);
    }

//    public List<JoinProjectRequestDTO> getRejectedProjects() {
//        return joinRequestRepository.findAllVolunteerRequestsByStatus(RequestStatus.REJECTED)
//                .stream()
//                .map(this::maPDto)
//                .toList();
//    }
}
