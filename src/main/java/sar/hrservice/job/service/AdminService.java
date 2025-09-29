package sar.hrservice.job.service;
import sar.hrservice.job.security.*;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import sar.hrservice.job.model.Admin;
import sar.hrservice.job.repository.AdminRepository;
import sar.hrservice.job.security.CustomUserDetails;

@Service
public class AdminService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService; // ✅ Inject JwtService

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService; // ✅ Initialize JwtService
    }

    public String authenticateAdmin(String usernameOrEmail, String password) {
        Optional<Admin> optionalAdmin = adminRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);

        if (optionalAdmin.isEmpty()) {
            throw new IllegalArgumentException("Admin not found.");
        }

        Admin admin = optionalAdmin.get();

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        // ✅ Generate and return JWT token for admin
        return jwtService.generateToken(new CustomUserDetails(admin), admin.getAdminId(), admin.getRole());
    }
}
