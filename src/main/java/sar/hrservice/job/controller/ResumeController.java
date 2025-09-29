package sar.hrservice.job.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Resume;
import sar.hrservice.job.service.ResumeService;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "*") // Allow frontend requests

public class ResumeController {

	private final ResumeService resumeService;

	public ResumeController(ResumeService resumeService) {
		this.resumeService = resumeService;
	}

	// ✅ Upload or update resume
	@PostMapping("/upload")
	public ResponseEntity<Map<String, Object>> uploadResume(@RequestParam("userId") UUID userId,
			@RequestParam("file") MultipartFile file) {

		Map<String, Object> response = new HashMap<>();
		try {
			Resume resume = resumeService.uploadResume(userId, file);
			response.put("message", "Resume uploaded successfully.");
			response.put("resumeId", resume.getResumeId());
			response.put("filePath", resume.getFilePath());
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("error", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (IOException e) {
			response.put("error", "File upload failed due to an internal error.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	// ✅ Fetch resume details (metadata)
	@GetMapping("/{userId}")
	public ResponseEntity<?> getResume(@PathVariable UUID userId) {
		Optional<Resume> resume = resumeService.getResume(userId);
		if (resume.isPresent()) {
			return ResponseEntity.ok(resume.get());
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Resume not found."));
	}

	// ✅ Download resume
	@GetMapping("/download/{userId}")
	public ResponseEntity<?> downloadResume(@PathVariable UUID userId) {
		try {
			Resource resource = resumeService.downloadResume(userId);
			String contentType = "application/pdf"; // Default to PDF, can be dynamic based on fileType

			return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType))
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
					.body(resource);
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", "Error downloading resume."));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
		}
	}

	// ✅ Delete resume
	@DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteResume(@PathVariable UUID userId) {
        resumeService.deleteResume(userId);
        return ResponseEntity.ok("Resume deleted successfully");
    }
}
