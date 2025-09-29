package sar.hrservice.job.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.EmployerProfile;
import sar.hrservice.job.service.EmployerNotFoundException;
import sar.hrservice.job.service.EmployerService;

@RestController
@RequestMapping("/api/employer")
@CrossOrigin(origins = "*") // Allow frontend requests
public class EmployerController {

	@Autowired
	private EmployerService employerService;

	@PostMapping("/register")
	public ResponseEntity<?> registerEmployer(@RequestBody Map<String, Object> payload) {
		try {
			// Extract companyName from JSON
			String companyName = (String) payload.get("companyName");

			// Convert map to Employer manually
			ObjectMapper mapper = new ObjectMapper();
			Map<String, Object> employerMap = (Map<String, Object>) payload.get("employer");
			Employer employer = mapper.convertValue(employerMap, Employer.class);

			Employer registered = employerService.registerEmployer(employer, companyName);
			return ResponseEntity.ok(registered);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
		}
	}

	@GetMapping("/employer-profile")
	public ResponseEntity<EmployerProfile> getEmployerProfile(@AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null || userDetails.getUsername() == null) {
			return ResponseEntity.status(401).build(); // Unauthorized if no user
		}

		try {
			Employer employer = employerService.findByUsername(userDetails.getUsername());
			EmployerProfile employerProfile = new EmployerProfile(employer);
			return ResponseEntity.ok(employerProfile); // Return the profile
		} catch (EmployerNotFoundException ex) { // Catch the EmployerNotFoundException explicitly
			return ResponseEntity.notFound().build(); // Return 404 if employer not found
		}
	}

}
