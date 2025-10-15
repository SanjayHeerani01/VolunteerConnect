package com.alina.volunteer_backend.controller;

import com.alina.volunteer_backend.dto.ApiResponse;
import com.alina.volunteer_backend.dto.VolunteerRegisterRequest;
import com.alina.volunteer_backend.entities.Users;
import com.alina.volunteer_backend.entities.Volunteer;
import com.alina.volunteer_backend.repositories.UserRepository;
import com.alina.volunteer_backend.repositories.VolunteerRepository;
import com.alina.volunteer_backend.services.JwtService;
import com.alina.volunteer_backend.services.VolunteerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/volunteer")
@RequiredArgsConstructor
public class VolunteerController  {

    @Autowired
    private VolunteerService volunteerService;

    @Autowired
    private VolunteerRepository volunteerRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/getvolunteeerDashbaord")
    public VolunteerRegisterRequest getVolunteerDashbaord(@RequestHeader("Authorization") String token) {
        try {
            // Remove "Bearer " prefix from token
            String jwt = token.substring(7);
//            System.out.println("Start");
            System.out.println(jwt);
//            System.out.println("Ends");
            String email = jwtService.extractEmail(jwt);

            Users user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Assuming Users entity is linked with Volunteer entity
            Volunteer volunteer = user.getVolunteer();

            // Create and fill VolunteerRegisterRequest DTO
            VolunteerRegisterRequest dto = new VolunteerRegisterRequest();
            dto.setFirstName(volunteer.getFirstName());
            dto.setLastName(volunteer.getLastName());
            dto.setEmail(user.getEmail());  // From Users
            dto.setBio(volunteer.getBio());
            dto.setSkills(volunteer.getSkills());
            dto.setAddress(volunteer.getAddress());
            dto.setTotalHoursVolunteered(volunteer.getTotalHoursVolunteered());
            dto.setTotalCompletedProjects(volunteer.getTotalCompletedProjects());
            dto.setAvailability(volunteer.getAvailability());
            dto.setPhoneNumber(volunteer.getPhoneNumber());
            dto.setExpertise(volunteer.getExpertise());
            dto.setRegistrationDate(volunteer.getJoinDate());

            return dto;

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch profile: " + e.getMessage());
        }
    }
    @PutMapping("/updatevolunteer")
    public ResponseEntity<?> updateVolunteer(@RequestBody VolunteerRegisterRequest volunteer, @RequestHeader("Authorization") String token)
    {

        String jwt = token.substring(7);
        System.out.println(jwt);
        String email = jwtService.extractEmail(jwt);

        System.out.println(volunteer.toString());
        System.out.println(email);
        Optional<Users> users = userRepository.findByEmail(email);
        if(users.isPresent())
        {
            String flag = volunteerService.volunteerUpdate(users.get().getId(), volunteer);
            if(!flag.equals("Updated SuccessFully"))
            {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed To Success");
            }
        }
        else
        {
            System.out.println("User doesn't founded");
        }

//        volunteerService.volunteerUpdate(email);
        return ResponseEntity.status(HttpStatus.CREATED).body("Updated");
    }
}
