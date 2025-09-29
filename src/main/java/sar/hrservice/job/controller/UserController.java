package sar.hrservice.job.controller;

import org.springframework.http.MediaType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.AppliedJobs;
import sar.hrservice.job.model.JobApply;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.UserProfile;
import sar.hrservice.job.repository.UserRepository;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.service.JobApplyService;
import sar.hrservice.job.service.ResumeService;
import sar.hrservice.job.service.UserService;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*") // Allow frontend requests

public class UserController {

	@Autowired
	private JobApplyService jobApplyService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private UserService userService;
	@Autowired
    private  PasswordEncoder passwordEncoder;


	// ✅ Ensure only authenticated users can access this endpoint
	@PreAuthorize("hasAuthority('ROLE_USER')")
	@GetMapping("/applied-jobs")
	public ResponseEntity<?> getAppliedJobs(@AuthenticationPrincipal CustomUserDetails userDetails) {
	    if (userDetails == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized: Please log in first."));
	    }

	    UUID userId = userDetails.getId(); // ✅ Get authenticated user's ID

	    try {
	        List<AppliedJobs> appliedJobs = jobApplyService.getApplicationsWithJobDetails(userId);
	        return ResponseEntity.ok(Map.of(
	            "count", appliedJobs.size(),
	            "jobs", appliedJobs // ✅ Return DTOs
	        ));

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	            .body(Map.of("error", "An error occurred while fetching applied jobs.", "details", e.getMessage()));
	    }
	}




	@GetMapping("/profile")
	public ResponseEntity<UserProfile> getUserProfile(@AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null || userDetails.getUsername() == null) {
	        return ResponseEntity.status(401).build(); // Return 401 Unauthorized with no body
	    }

	    User user = userService.findByUsername(userDetails.getUsername());
	    
	    if (user == null) {
	        return ResponseEntity.notFound().build();
	    }

	    UserProfile userProfile = new UserProfile(user);

	    return ResponseEntity.ok(userProfile);
	}
	
	 @DeleteMapping("/{userId}")
	    public ResponseEntity<?> deleteUser(@PathVariable UUID userId) {
	        boolean deleted = userService.deleteUser(userId);
	        if (deleted) {
	            return ResponseEntity.ok().body("User deleted successfully.");
	        } else {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
	        }
	    }
	
	


}
