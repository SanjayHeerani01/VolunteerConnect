package com.alina.volunteer_backend.controller;

import com.alina.volunteer_backend.JwtResponse;
import com.alina.volunteer_backend.dto.*;
import com.alina.volunteer_backend.entities.*;
import com.alina.volunteer_backend.repositories.OrganizationRepository;
import com.alina.volunteer_backend.repositories.UserRepository;
import com.alina.volunteer_backend.repositories.VolunteerRepository;
import com.alina.volunteer_backend.services.EmailService;
import com.alina.volunteer_backend.services.JwtService;
import com.alina.volunteer_backend.services.OtpService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private String uploadDir;
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final UserRepository userRepository;
    private final VolunteerRepository volunteerRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;
    private final EmailService emailService;


    @Transactional
    @PostMapping("/register/volunteer")
    public ResponseEntity<?> registerVolunteer(@RequestBody VolunteerRegisterRequest request) {

        logger.info("Attempting to register volunteer with email: {}", request.getEmail());

        if (!request.isTermsAccepted()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "You must accept the terms and conditions.", null));
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Email already exists.", null));
        }
        // Generate OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        emailService.sendOtp(request.getEmail(), otp);

            // Save temporary signup data and OTP
        otpService.storeOtp(request.getEmail(), otp, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "OTP sent to your email.", null));
    }

    @Transactional
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest req) {
        OtpService.PendingSignup data = otpService.getByEmailAndOtp(req.getEmail(), req.getOtp());
        if (data == null) {
            return ResponseEntity.badRequest().body("OTP session expired.");
        }

        if (req.getAttempts() >= 3) {
            otpService.removeOtpByEmail(data.signupData instanceof VolunteerRegisterRequest v ? v.getEmail() : null);
            return ResponseEntity.badRequest().body("Maximum attempts exceeded.");
        }

        if (data.otp.equals(req.getOtp())) {
            if (data.signupData instanceof VolunteerRegisterRequest volunteerRequest) {
                // Final check for duplication
                if (userRepository.existsByEmail(volunteerRequest.getEmail())) {
                    return ResponseEntity.badRequest().body("Email already registered.");
                }

                Users user = new Users();
                user.setEmail(volunteerRequest.getEmail());
                user.setPassword(passwordEncoder.encode(volunteerRequest.getPassword()));
                user.setRole(Role.VOLUNTEER);
                user.setTermsAccepted(true);
                userRepository.save(user);

                Volunteer volunteer = new Volunteer();
                volunteer.setFirstName(volunteerRequest.getFirstName());
                volunteer.setLastName(volunteerRequest.getLastName());
                volunteer.setUser(user);
                volunteer.setBio(volunteerRequest.getBio());
                volunteer.setTotalHoursVolunteered(volunteerRequest.getTotalHoursVolunteered());
                volunteer.setTotalCompletedProjects(volunteerRequest.getTotalCompletedProjects());
                volunteer.setAvailability(volunteerRequest.getAvailability());
                volunteer.setPhoneNumber(volunteerRequest.getPhoneNumber());
                volunteer.setAddress(volunteerRequest.getAddress());
                volunteer.setExpertise(volunteerRequest.getExpertise());
                volunteer.setSkills(volunteerRequest.getSkills());

                volunteerRepository.save(volunteer);

                otpService.removeOtpByEmail(data.signupData instanceof OrganizationRegisterRequest v ? v.getEmail() : null);
                String token = jwtService.generateToken(user);

                return ResponseEntity.ok(new ApiResponse<>(true, "Volunteer registered successfully", new JwtResponse(token)));

            } else if (data.signupData instanceof OrganizationRegisterRequest orgRequest) {
                // Handle organization registration here if needed in future
            }

            otpService.removeOtpByEmail(data.signupData instanceof OrganizationRegisterRequest v ? v.getEmail() : null);
            return ResponseEntity.ok("OTP verified and account created.");
        } else {
            data.attempts++;
            return ResponseEntity.badRequest().body("Incorrect OTP. Attempts left: " + (3 - data.attempts));
        }
    }

    @PostMapping("/register/organization")
    public ResponseEntity<?> registerOrganization(@RequestBody OrganizationRegisterRequest request) {
        logger.info("Attempting to register organization with email: {}", request.getEmail());

        if (!request.isTermsAccepted()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "You must accept the terms and conditions.", null));
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Email already exists.", null));
        }

        Users user = new Users();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ORGANIZATION);
        user.setTermsAccepted(true);

        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setPhoneNumber(request.getPhoneNumber());
        organization.setIndustry(request.getIndustry());
        organization.setAddress(request.getAddress());
        organization.setUser(user);

        user.setOrganization(organization); // optional if bidirectional

        userRepository.save(user); // cascade should save organization

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "Organization registered successfully", new JwtResponse(token)));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        logger.info("Login attempt for email: {}", loginRequest.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(), loginRequest.getPassword()
                    )
            );
            Users user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            String token = jwtService.generateToken(user);
            return ResponseEntity.ok(new ApiResponse<>(true, "Login successful",
                    new LoginResponse(token, user.getRole())));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, "Invalid credentials", null));
        }
    }

    @PostMapping("/oauth")
    public ResponseEntity<?> receiveOAuthUser(@RequestBody Map<String, Object> userData) {
        logger.info("OAuth user data received: {}", userData);
        return ResponseEntity.ok(new ApiResponse<>(true, "OAuth data received", userData));
    }
}
