package com.alina.volunteer_backend.services;

import com.alina.volunteer_backend.entities.JoinRequest;
import com.alina.volunteer_backend.entities.Project;
import com.alina.volunteer_backend.entities.Volunteer;
import com.alina.volunteer_backend.repositories.JoinRequestRepository;
import com.alina.volunteer_backend.repositories.ProjectRepository;
import com.alina.volunteer_backend.repositories.UserRepository;
import com.alina.volunteer_backend.repositories.VolunteerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JoinRequestService {
    @Autowired
    private JoinRequestRepository joinRequestRepository;
    @Autowired
    private VolunteerRepository volunteerRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;

    public void requestToJoin(Long volunteerId, Long projectId){
        Volunteer volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(()->new RuntimeException("Volunteer not found"));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(()->new RuntimeException("Project not found"));
        JoinRequest joinRequest = new JoinRequest();

    }

}
