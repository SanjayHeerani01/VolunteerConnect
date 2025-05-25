package com.alina.volunteer_backend.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class OtpService {

    private final Map<String, PendingSignup> otpMapByEmail = new HashMap<>();
    private final Map<String, String> emailByOtp = new HashMap<>(); // NEW

    public void storeOtp(String email, String otp, Object signupData) {
        PendingSignup data = new PendingSignup(otp, signupData);
        otpMapByEmail.put(email, data);
        emailByOtp.put(otp, email); // Store mapping from OTP to email
    }

    public PendingSignup getByEmailAndOtp(String otp, String Email) {
        String email = emailByOtp.get(otp);
        if (email == null) return null;
        return otpMapByEmail.get(email);
    }

    public void removeOtpByEmail(String email) {
        PendingSignup data = otpMapByEmail.remove(email);
        if (data != null) {
            emailByOtp.remove(data.otp);
        }
    }

    public static class PendingSignup {
        public String otp;
        public int attempts = 0;
        public Object signupData;

        public PendingSignup(String otp, Object signupData) {
            this.otp = otp;
            this.signupData = signupData;
        }
    }
}
