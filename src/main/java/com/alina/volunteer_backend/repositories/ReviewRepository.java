package com.alina.volunteer_backend.repositories;

import com.alina.volunteer_backend.entities.Review;
import com.alina.volunteer_backend.entities.Volunteer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProject_AssignedVolunteer(Volunteer volunteer);
}
