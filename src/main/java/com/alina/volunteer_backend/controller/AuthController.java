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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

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

        // Store signup data and OTP
        otpService.storeOtp(request.getEmail(), otp, request);

        return ResponseEntity.ok(new ApiResponse<>(true, "OTP sent to your email.", null));
    }

    @Transactional
    @PostMapping("/register/organization")
    public ResponseEntity<?> registerOrganization(@RequestBody OrganizationRegisterRequest request) {
        logger.info("Attempting to register organization with email: {}", request.getEmail());

        if (!request.isTermsAccepted()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "You must accept the terms and conditions.", null));
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Email already exists.", null));
        }

        // Generate OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        emailService.sendOtp(request.getEmail(), otp);

        // Store signup data and OTP
        otpService.storeOtp(request.getEmail(), otp, request);

        return ResponseEntity.ok(new ApiResponse<>(true, "OTP sent to your email.", null));
    }

    @Transactional
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest req) {
        logger.info("Verifying OTP for email: {}, otp: {}", req.getEmail(), req.getOtp());
        OtpService.PendingSignup data = otpService.getByOtp(req.getOtp());

        if (data == null) {
            return ResponseEntity.badRequest().body("OTP session expired or invalid.");
        }

        if (req.getAttempts() >= 3) {
            otpService.removeByOtp(req.getEmail());
            return ResponseEntity.badRequest().body("Maximum attempts exceeded.");
        }

        if (data.otp.trim().equals(req.getOtp().trim())) {
            if (data.signupData instanceof VolunteerRegisterRequest volunteerRequest) {
                if (userRepository.existsByEmail(volunteerRequest.getEmail())) {
                    return ResponseEntity.badRequest().body("Email already registered.");
                }

                Users user = new Users();
                user.setEmail(volunteerRequest.getEmail());
                user.setPassword(passwordEncoder.encode(volunteerRequest.getPassword()));
                user.setRole(Role.VOLUNTEER);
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
                volunteer.setTermsAccepted(volunteerRequest.isTermsAccepted());

                volunteerRepository.save(volunteer);

                otpService.removeByOtp(volunteerRequest.getEmail());
                String token = jwtService.generateToken(user);

                return ResponseEntity.ok(new ApiResponse<>(true, "Volunteer registered successfully", new JwtResponse(token)));

            } else if (data.signupData instanceof OrganizationRegisterRequest orgRequest) {
                if (userRepository.existsByEmail(orgRequest.getEmail())) {
                    return ResponseEntity.badRequest().body("Email already registered.");
                }

                Users user = new Users();
                user.setEmail(orgRequest.getEmail());
                user.setPassword(passwordEncoder.encode(orgRequest.getPassword()));
                user.setRole(Role.ORGANIZATION);

                Organization organization = new Organization();
                organization.setName(orgRequest.getName());
                organization.setPhoneNumber(orgRequest.getPhoneNumber());
                organization.setIndustry(orgRequest.getIndustry());
                organization.setAddress(orgRequest.getAddress());
                organization.setUser(user);

                user.setOrganization(organization);

                userRepository.save(user);

                otpService.removeByOtp(orgRequest.getEmail());
                String token = jwtService.generateToken(user);

                return ResponseEntity.ok(new ApiResponse<>(true, "Organization registered successfully", new JwtResponse(token)));
            }

            otpService.removeByOtp(req.getEmail());
            return ResponseEntity.ok("OTP verified and account created.");
        } else {
            otpService.incrementAttempt(req.getEmail());
            int attemptsLeft = 3 - (req.getAttempts() + 1);
            return ResponseEntity.badRequest().body("Incorrect OTP. Attempts left: " + attemptsLeft);
        }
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
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            // Remove "Bearer " prefix from token
            String jwt = token.substring(7);
            String email = jwtService.extractEmail(jwt);

            Users user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));


            // You can return both user and volunteer info in a DTO
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Failed to fetch profile: " + e.getMessage()));
        }
    }
}
