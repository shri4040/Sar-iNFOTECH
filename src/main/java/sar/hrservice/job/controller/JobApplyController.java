package sar.hrservice.job.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import sar.hrservice.job.model.JobApply;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.service.JobApplyService;

import java.util.UUID;

@RestController
@RequestMapping("/api/job-apply")
@CrossOrigin(origins = "*") // Allow frontend requests

public class JobApplyController {

	@Autowired
	private JobApplyService jobApplyService;

	@PreAuthorize("hasAuthority('ROLE_USER')")
	@PostMapping("/apply")
	public ResponseEntity<?> applyForJob(
	        @RequestParam Long jobId, 
	        @RequestParam UUID resumeId, 
	        @RequestParam UUID userId) {

	    System.out.println("Received API Call -> jobId: " + jobId + ", resumeId: " + resumeId + ", userId: " + userId);

	    JobApply jobApply = jobApplyService.applyForJob(jobId, userId, resumeId);
	    return ResponseEntity.ok(jobApply);
	}


	// ✅ Cancel a job application (Only for authenticated users)
	@PreAuthorize("hasAuthority('ROLE_USER')")
	@DeleteMapping("/cancel/{applicationId}")
	public ResponseEntity<?> cancelApplication(@RequestParam UUID userId,
			@PathVariable UUID applicationId) {

		if (userId == null) {
			return ResponseEntity.status(401).body("Unauthorized: Please log in first.");
		}

		jobApplyService.deleteJobApplication(applicationId);
		return ResponseEntity.ok("Job application canceled successfully.");
	}
}
