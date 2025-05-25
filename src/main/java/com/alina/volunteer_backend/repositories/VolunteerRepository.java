package com.alina.volunteer_backend.repositories;

import com.alina.volunteer_backend.entities.Volunteer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VolunteerRepository extends JpaRepository<Volunteer, Long> {
    Optional<Object> findByUser(Authentication user);
}

