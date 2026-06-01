package com.project.backend.service;

import org.springframework.stereotype.Service;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {
    // Stockage temporaire des OTP (En production, préférez Redis ou une table DB
    // avec expiration)
    private final ConcurrentHashMap<String, OtpData> otpStorage = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public String generateOtp(String email) {
        String normalizedEmail = email.toLowerCase().trim();
        String code = String.format("%04d", random.nextInt(10000));
        otpStorage.put(normalizedEmail, new OtpData(code, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(10)));
        System.out.println("✅ OTP généré pour " + normalizedEmail + ": " + code);
        return code;
    }

    public boolean verifyOtp(String email, String code) {
        String normalizedEmail = email.toLowerCase().trim();
        System.out.println("🔍 Vérification OTP pour: " + normalizedEmail + " avec code: " + code);
        OtpData data = otpStorage.get(normalizedEmail);
        if (data == null)
            return false;

        if (System.currentTimeMillis() > data.expiryTime) {
            otpStorage.remove(email);
            return false;
        }

        boolean isValid = data.code.equals(code);
        if (isValid) {
            otpStorage.remove(email); // Code à usage unique
        }
        return isValid;
    }

    private static class OtpData {
        String code;
        long expiryTime;

        OtpData(String code, long expiryTime) {
            this.code = code;
            this.expiryTime = expiryTime;
        }
    }
}
