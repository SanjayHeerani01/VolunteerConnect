package com.alina.volunteer_backend.services;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    public static class PendingSignup {
        public String email;
        public String otp;
        public Object signupData;
        public int attempts;
        public byte[] profileImage;

        public PendingSignup(String email, String otp, Object signupData) {
            this.email = email;
            this.otp = otp;
            this.signupData = signupData;
            this.attempts = 0;
        }
    }

    // Stores OTP data by email
    private final Map<String, PendingSignup> otpStore = new ConcurrentHashMap<>();

    // Reverse lookup: OTP -> email
    private final Map<String, String> otpToEmailMap = new ConcurrentHashMap<>();

    public void storeOtp(String email, String otp, Object signupData) {
        PendingSignup pending = new PendingSignup(email, otp, signupData);
        otpStore.put(email, pending);
        otpToEmailMap.put(otp, email);
    }

    public PendingSignup getByOtp(String otp) {
        String email = otpToEmailMap.get(otp);
        if (email != null) {
            PendingSignup data = otpStore.get(email);
            if (data != null && data.otp.equals(otp)) {
                return data;
            }
        }
        return null;
    }

    public void incrementAttempt(String otp) {
        PendingSignup data = getByOtp(otp);
        if (data != null) {
            data.attempts++;
        }
    }

    public void removeByOtp(String otp) {
        String email = otpToEmailMap.remove(otp);
        if (email != null) {
            otpStore.remove(email);
        }
    }
}
