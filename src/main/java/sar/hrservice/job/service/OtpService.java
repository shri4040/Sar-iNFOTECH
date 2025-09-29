package sar.hrservice.job.service;

import java.util.UUID;

public interface OtpService {
    String generateAndStoreOtp(String userId);
    boolean verifyOtp(UUID id, String otp);
    void clearOtp(String userId);
}

