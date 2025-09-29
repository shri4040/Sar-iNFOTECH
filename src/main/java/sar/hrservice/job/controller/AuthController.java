package sar.hrservice.job.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import sar.hrservice.job.model.Login;
import sar.hrservice.job.model.Role;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.Admin;
import sar.hrservice.job.model.Employer;
import sar.hrservice.job.repository.UserRepository;
import sar.hrservice.job.repository.AdminRepository;
import sar.hrservice.job.repository.EmployerRepository;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.security.JwtService;
import sar.hrservice.job.service.UserService;
import sar.hrservice.job.service.AdminService;
import sar.hrservice.job.service.EmailService;
import sar.hrservice.job.service.EmployerService;
import sar.hrservice.job.service.OtpService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") 
public class AuthController {

	private final UserService userService;
	private final AdminService adminService;
	private final UserRepository userRepository;
	private final AdminRepository adminRepository;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final EmployerRepository employerRepository;
	private final EmployerService employerService;
	private final EmailService emailService;
	private final OtpService otpService;
	private final PasswordEncoder passwordEncoder;



	public AuthController(UserService userService, AdminService adminService, UserRepository userRepository,
			AdminRepository adminRepository, EmployerRepository employerRepository, EmployerService employerService,
			AuthenticationManager authenticationManager, JwtService jwtService, EmailService emailService,OtpService otpService,PasswordEncoder passwordEncoder) {
		this.userService = userService;
		this.adminService = adminService;
		this.userRepository = userRepository;
		this.adminRepository = adminRepository;
		this.employerRepository = employerRepository;
		this.employerService = employerService;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.emailService=emailService;
		this.otpService=otpService;
		this.passwordEncoder=passwordEncoder;
	}

	// ✅ User Registration
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@RequestBody User user) {
		try {
			User savedUser = userService.registerUser(user);
	        // Include userId in the response so frontend can use it
	        Map<String, Object> response = new HashMap<>();
	        response.put("message", "User registered successfully!");
	        response.put("userId", savedUser.getId());

	        return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ResponseMessage("Error: " + e.getMessage()));
		}
	}

	// ✅ Login for Users & Admins
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Login login) {
		try {
			Optional<User> userOpt = userRepository.findByUsernameOrEmail(login.getUsernameOrEmail(),
					login.getUsernameOrEmail());
			Optional<Admin> adminOpt = adminRepository.findByUsernameOrEmail(login.getUsernameOrEmail(),
					login.getUsernameOrEmail());
			Optional<Employer> employerOpt = employerRepository.findByUsernameOrEmail(login.getUsernameOrEmail(), login.getUsernameOrEmail());


			// 🔹 Validate role selection
			if (login.getRole() == null) {
				return ResponseEntity.badRequest()
						.body(new ResponseMessage("Please select a valid role: USER or ADMIN or Employer."));
			}

			// ✅ User login
			if (userOpt.isPresent()) {
				if (login.getRole() != Role.USER) { // 🔹 Check if the selected role is incorrect
					return ResponseEntity.badRequest()
							.body(new ResponseMessage("Incorrect role. Please select 'USER' to log in as a user."));
				}

				Authentication authentication = authenticationManager.authenticate(
						new UsernamePasswordAuthenticationToken(login.getUsernameOrEmail(), login.getPassword()));

				if (!authentication.isAuthenticated()) {
					throw new UsernameNotFoundException("Invalid credentials for User!");
				}
				User user = userOpt.get();
				CustomUserDetails userDetails = new CustomUserDetails(userOpt.get());
				String token = jwtService.generateToken(userDetails, user.getId(), user.getRole());

				return ResponseEntity.ok().body(new LoginResponse("User login successful!", token, "USER"));
			}

			// ✅ Admin login
			if (adminOpt.isPresent()) {
				if (login.getRole() != Role.ADMIN) { // 🔹 Check if the selected role is incorrect
					return ResponseEntity.badRequest()
							.body(new ResponseMessage("Incorrect role. Please select 'ADMIN' to log in as an admin."));
				}

				Authentication authentication = authenticationManager.authenticate(
						new UsernamePasswordAuthenticationToken(login.getUsernameOrEmail(), login.getPassword()));

				if (!authentication.isAuthenticated()) {
					throw new UsernameNotFoundException("Invalid credentials for Admin!");
				}
				Admin admin = adminOpt.get();
				CustomUserDetails adminDetails = new CustomUserDetails(adminOpt.get());
				String token = jwtService.generateToken(adminDetails, admin.getAdminId(), admin.getRole());

				return ResponseEntity.ok().body(new LoginResponse("Admin login successful!", token, "ADMIN"));
			}
			
			// ✅ Employer login
			if (employerOpt.isPresent()) {
			    if (login.getRole() != Role.EMPLOYER) {
			        return ResponseEntity.badRequest().body(new ResponseMessage("Incorrect role. Please select 'EMPLOYER' to log in as an employer."));
			    }

			    Authentication authentication = authenticationManager.authenticate(
			        new UsernamePasswordAuthenticationToken(login.getUsernameOrEmail(), login.getPassword())
			    );

			    if (!authentication.isAuthenticated()) {
			        throw new UsernameNotFoundException("Invalid credentials for Employer!");
			    }

			    Employer employer = employerOpt.get();
			    CustomUserDetails employerDetails = new CustomUserDetails(employer);
			    String token = jwtService.generateToken(employerDetails, employer.getEmployerId(), employer.getRole());

			    return ResponseEntity.ok().body(new LoginResponse("Employer login successful!", token, "EMPLOYER",employer.getCompany().getCompanyId().toString() ));
			}


			throw new UsernameNotFoundException("Invalid username or email!");

		} catch (Exception e) {
			return ResponseEntity.badRequest().body(new ResponseMessage("Error: " + e.getMessage()));
		}
		
		
	}
	
	
	@PostMapping("/forgot-password")
	public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
	    String identifier = request.get("emailOrUsername");

	    Optional<User> userOpt = userRepository.findByUsernameOrEmail(identifier, identifier);
	    Optional<Employer> employerOpt = employerRepository.findByUsernameOrEmail(identifier, identifier);

	    if (userOpt.isEmpty() && employerOpt.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No account found.");
	    }

	    String email;
	    String role;
	    UUID id;

	    if (userOpt.isPresent()) {
	        User user = userOpt.get();
	        email = user.getEmail();
	        id = user.getId();
	        role = "USER";
	    } else {
	        Employer employer = employerOpt.get();
	        email = employer.getEmail();
	        id = employer.getEmployerId();
	        role = "EMPLOYER";
	    }

	    String otp = otpService.generateAndStoreOtp(id.toString()); // UUID stored as string
	    emailService.sendOtpEmail(email, otp);

	    return ResponseEntity.ok(Map.of("message", "OTP sent", "role", role, "id", id.toString()));
	}
	
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {
	    String idStr = req.get("id"); // or "userId" if that's what you're sending
	    String otp = req.get("otp");

	    if (idStr == null || otp == null) {
	        return ResponseEntity.badRequest().body("Missing ID or OTP");
	    }

	    UUID userId = UUID.fromString(idStr); // Convert string to UUID

	    if (otpService.verifyOtp(userId, otp)) {
	        return ResponseEntity.ok("OTP verified");
	    } else {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired OTP");
	    }
	}
	
	

	
	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> req) {
	    String userId = req.get("userId");
	    String newPassword = req.get("newPassword");
	    String role = req.get("role");

	    if (role.equals("USER")) {
	        Optional<User> userOpt = userRepository.findById(UUID.fromString(userId));
	        if (userOpt.isPresent()) {
	            User user = userOpt.get();
	            user.setPassword(passwordEncoder.encode(newPassword));
	            userRepository.save(user);
	        }
	    } else if (role.equals("EMPLOYER")) {
	        Optional<Employer> employerOpt = employerRepository.findById(UUID.fromString(userId));
	        if (employerOpt.isPresent()) {
	            Employer employer = employerOpt.get();
	            employer.setPassword(passwordEncoder.encode(newPassword));
	            employerRepository.save(employer);
	        }
	    }

	    otpService.clearOtp(userId);
	    return ResponseEntity.ok("Password updated successfully");
	}





	// ✅ Helper ResponseMessage class
	public static class ResponseMessage {
		private String message;

		public ResponseMessage(String message) {
			this.message = message;
		}

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}
	}

	// ✅ Helper LoginResponse class
	public static class LoginResponse {
		private String message;
		private String token;
		private String role;
		private String companyId; // ✅ add this
		
		public LoginResponse(String message, String token, String role) {
			this.message = message;
			this.token = token;
			this.role = role;
			this.companyId = null;
		}



		public LoginResponse(String message, String token, String role, String companyId) {
			this.message = message;
			this.token = token;
			this.role = role;
			this.companyId = companyId;
		}

		public String getMessage() {
			return message;
		}

		public String getToken() {
			return token;
		}

		public String getRole() {
			return role;
		}
		
		public String companyId() {
			return companyId;
		}
	}
	
	

}
