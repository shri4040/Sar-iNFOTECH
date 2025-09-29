package sar.hrservice.job.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sar.hrservice.job.model.ApplicationStatus;
import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.JobApplicationDTO;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.UserListDTO;
import sar.hrservice.job.model.UserProfile;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.service.EmployerService;
import sar.hrservice.job.service.JobApplyService;
import sar.hrservice.job.service.UserService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	@Autowired
	private JobApplyService jobApplyService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private EmployerService employerService;



	private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

	@GetMapping("/job-applications/{jobId}")
	public ResponseEntity<Page<JobApplicationDTO>> getApplicationsByJobId(@PathVariable Long jobId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		if (jobId <= 0) {
			logger.warn("Invalid job ID: {}", jobId);
			return ResponseEntity.badRequest().body(Page.empty());
		}

		if (page < 0)
			page = 0;
		if (size < 1)
			size = 10;
		if (size > 50)
			size = 50;

		Page<JobApplicationDTO> applications = jobApplyService.getApplicationsByJob_JobId(jobId, page, size);

		if (applications.isEmpty()) {
			return ResponseEntity.noContent().build();
		}

		return ResponseEntity.ok(applications);
	}
	
	

	@GetMapping("/applicant-profile")
    public ResponseEntity<UserProfile> getUserProfile(@RequestParam("userId") String userId) {
        try {
            UUID uuid = UUID.fromString(userId); // Convert String to UUID
            User user = userService.findById(uuid);

            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            UserProfile userProfile = new UserProfile(user);
            return ResponseEntity.ok(userProfile);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null); // Return 400 Bad Request if UUID is invalid
        }
    }
	
	
	 @PutMapping("/{jobApplicationId}/status")
	    public ResponseEntity<String> updateApplicationStatus(
	            @PathVariable UUID jobApplicationId,
	            @RequestBody Map<String, String> request) {

	        try {
	            ApplicationStatus newStatus = ApplicationStatus.valueOf(request.get("status"));
	            boolean updated = jobApplyService.updateApplicationStatus(jobApplicationId, newStatus);

	            if (updated) {
	                return ResponseEntity.ok("Application status updated successfully.");
	            } else {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job application not found.");
	            }
	        } catch (IllegalArgumentException e) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid status value.");
	        }
	    }
	 
	 @GetMapping
	    public List<UserListDTO> getAllUsers() {
	        return userService.getAllUsers(); // This should return a list of UserListDTO
	    }
	 
	 @GetMapping("/employerlist")
	 public ResponseEntity<List<Employer>> getAllEmployers() {
	     List<Employer> employers = employerService.getAllUsers();
	     return ResponseEntity.ok(employers);
	 }



}
