package com.alina.volunteer_backend.controller;

import com.alina.volunteer_backend.dto.OrganizationRegisterRequest;
import com.alina.volunteer_backend.entities.Organization;
import com.alina.volunteer_backend.entities.Users;
import com.alina.volunteer_backend.repositories.UserRepository;
import com.alina.volunteer_backend.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/organization")
@RequiredArgsConstructor
public class OrganizationController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/getorganizationDashbaord")
    public OrganizationRegisterRequest getOrganizationDashbaord(@RequestHeader("Authorization") String token){
        try{
            String jwt = token.substring(7);
            String email = jwtService.extractEmail(jwt);

            Users user = userRepository.findByEmail(email).orElseThrow(()->
                    new RuntimeException("User not found..!"));

            Organization organization = user.getOrganization();
            OrganizationRegisterRequest dto = new OrganizationRegisterRequest();
            dto.setName(organization.getName());
            return dto;
        }catch (Exception e){
            throw new RuntimeException("Failed to fetch data..!"+ e.getMessage());
        }
    }
}
