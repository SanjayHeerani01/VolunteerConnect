package com.alina.volunteer_backend.services;

import com.alina.volunteer_backend.dto.VolunteerRegisterRequest;
import com.alina.volunteer_backend.entities.Volunteer;
import com.alina.volunteer_backend.repositories.VolunteerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VolunteerService {

    @Autowired
    private VolunteerRepository volunteerRepository;

    public Volunteer getVolunteer(Long id) {
        return volunteerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Volunteer not found with ID: " + id));
    }


    public String volunteerUpdate(Long id, VolunteerRegisterRequest volunteer)
    {
        Volunteer volunteer1 =  volunteerRepository.findById(id).orElseThrow(() -> new RuntimeException("Volunteer Not Found"));
        volunteer1.setFirstName(volunteer.getFirstName());
        volunteer1.setAvailability(volunteer.getAvailability());
        volunteer1.setAddress(volunteer.getAddress());
        volunteer1.setSkills(volunteer.getSkills());
        volunteer1.setBio(volunteer.getBio());
        volunteer1.setPhoneNumber(volunteer.getPhoneNumber());
//        volunteer1.setExpertise(volunteer.getExpertise());
        volunteerRepository.save(volunteer1);
        return "Updated SuccessFully";
    }


//    public VolunteerRegisterRequest updateVolunteer(VolunteerRegisterRequest volunteer, Long id) {
//        Volunteer volunteer1 = volunteerRepository.findById(id).orElseThrow(()-> new RuntimeException("Volunteer not found "+id));
//
//        if(volunteer1 == null){
//            System.out.println("Volunteer not found "+id);
//        }else {
//            volunteer1.setFirstName(volunteer.getFirstName());
//            volunteer1.setLastName(volunteer.getLastName());
//            volunteer1.setAvailability(volunteer.getAvailability());
//            volunteer1.setExpertise(volunteer.getExpertise());
//            volunteer1.setAddress(volunteer.getAddress());
//            volunteer1.set(volunteer.getEmail());
//            volunteer1.setFirstName(volunteer.getFirstName());
//            volunteer1.setFirstName(volunteer.getFirstName());
//            volunteer1.setFirstName(volunteer.getFirstName());
//        }
//    }
}
