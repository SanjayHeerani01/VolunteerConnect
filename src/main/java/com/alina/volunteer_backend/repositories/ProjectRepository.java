package com.alina.volunteer_backend.repositories;

import com.alina.volunteer_backend.dto.JoinProjectRequestDTO;
import com.alina.volunteer_backend.dto.ProjectDTO;
import com.alina.volunteer_backend.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByAssignedVolunteerAndStatus(Volunteer volunteer, ProjectStatus status);
    List<Project> findByAssignedVolunteerIsNullAndStatus(ProjectStatus status);
    List<Project> findByOrganizationId(Long organizationId);
    @Query("SELECT p FROM Project p " +
            "WHERE p.id NOT IN (" +
            "   SELECT jr.project.id FROM JoinRequest jr WHERE jr.volunteer.id = :volunteerId" +
            ")")
    List<Project> findAvailableProjectsForVolunteer(@Param("volunteerId") Long volunteerId);
}
