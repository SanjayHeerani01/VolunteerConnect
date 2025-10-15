package com.alina.volunteer_backend.repositories;

import com.alina.volunteer_backend.dto.JoinProjectRequestDTO;
import com.alina.volunteer_backend.entities.JoinRequest;
import com.alina.volunteer_backend.entities.ProjectStatus;
import com.alina.volunteer_backend.entities.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    Optional<JoinRequest> findByVolunteerIdAndProjectId(Long volunteerId, Long projectId);
    List<JoinRequest> findAllVolunteerRequestsByStatus(RequestStatus status);
    List<JoinRequest> findByProjectIdIn(List<Long> projectIds);


    List<JoinProjectRequestDTO> findByStatus(ProjectStatus status);

    Optional<Object> findByOrganizationId(Long organizationId);

    List<JoinRequest> findByVolunteerIdAndStatus(Long volunteerId, RequestStatus status);

    List<JoinRequest> findByVolunteerId(Long volunteerId);
}
