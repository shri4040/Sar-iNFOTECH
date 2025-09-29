package sar.hrservice.job.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class OtpServiceImpl implements OtpService {

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> expiryMap = new ConcurrentHashMap<>();

    @Override
    public String generateAndStoreOtp(String userId) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        otpStorage.put(userId, otp);
        expiryMap.put(userId, LocalDateTime.now().plusMinutes(10)); // valid for 10 mins
        return otp;
    }

    @Override
    public boolean verifyOtp(UUID id, String otp) {
        if (id == null || otp == null) {
            throw new IllegalArgumentException("ID or OTP cannot be null");
        }

        String key = id.toString();

        if (!otpStorage.containsKey(key)) {
            return false;
        }

        LocalDateTime expiry = expiryMap.get(key);
        if (expiry == null || expiry.isBefore(LocalDateTime.now())) {
            clearOtp(key); // Clean up expired OTP
            return false;
        }

        String storedOtp = otpStorage.get(key);
        boolean isValid = storedOtp.equals(otp);

        if (isValid) {
            clearOtp(key); // One-time use
        }

        return isValid;
    }

    @Override
    public void clearOtp(String userId) {
        otpStorage.remove(userId);
        expiryMap.remove(userId);
    }
}
