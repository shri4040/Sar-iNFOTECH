package sar.hrservice.job.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import sar.hrservice.job.model.ApplicationStatus;
import sar.hrservice.job.model.AppliedJobs;
import sar.hrservice.job.model.Job;
import sar.hrservice.job.model.JobApplicationDTO;
import sar.hrservice.job.model.JobApply;
import sar.hrservice.job.model.User;
import sar.hrservice.job.repository.JobApplyRepository;
import sar.hrservice.job.repository.JobRepository;
import sar.hrservice.job.repository.ResumeRepository;
import sar.hrservice.job.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobApplyService {

	@Autowired
	private JobApplyRepository jobApplyRepository;
	
	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private ResumeRepository resumeRepository;
	
	@Autowired
    private EmailService emailService;
	
	@Autowired
	private UserRepository userRepository;

	private static final Logger logger = LoggerFactory.getLogger(JobApplyService.class);

	// Apply for a job
	public JobApply applyForJob(Long jobId, UUID userId, UUID resumeId) {
	    // Check if the user has at least one resume
	    if (!resumeRepository.existsByUserId(userId)) {
	        throw new IllegalArgumentException("User must upload a resume before applying for a job.");
	    }

	    // Check if the user has already applied for this job
	    if (jobApplyRepository.existsByJob_JobIdAndUser_Id(jobId, userId)) {
	        throw new IllegalArgumentException("User has already applied for this job.");
	    }

	    Job job = jobRepository.findById(jobId)
	            .orElseThrow(() -> new IllegalArgumentException("Job not found"));

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new IllegalArgumentException("User not found"));

	    JobApply jobApply = new JobApply();
	    jobApply.setJob(job);
	    jobApply.setUser(user); // ✅ Set the User entity directly
	    jobApply.setResumeId(resumeId);
	    jobApply.setApplicationStatus(ApplicationStatus.UNDER_REVIEW); // ✅ Set default status

	    JobApply savedApplication = jobApplyRepository.save(jobApply);
	    logger.info("User {} applied for job {} with resume {}", userId, jobId, resumeId);

	    // ✅ Send job application email
	    emailService.sendJobApplicationEmail(user.getEmail(), job.getJobTitle());

	    return savedApplication;
	}


	// Get a job application by ID
	public Page<JobApplicationDTO> getApplicationsByJob_JobId(Long jobId, int page, int size) {
	    Pageable pageable = PageRequest.of(page, size);
	    Page<JobApply> applications = jobApplyRepository.findApplicationsByJobId(jobId, pageable);

	    return applications.map(jobApply -> new JobApplicationDTO(
	        jobApply.getJobApplicationId(),
	        jobApply.getJob().getJobId(),
	        jobApply.getUser().getId(), // ✅ Use getUser().getId()
	        jobApply.getResumeId(),
	        jobApply.getApplicationStatus(),
	        jobApply.getUser().getFullName()
	    ));
	}




	// Get all job applications (with pagination)
	public Page<JobApply> getAllJobApplications(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		return jobApplyRepository.findAll(pageable);
	}

	// Get applications by user
	public List<JobApply> getApplicationsByUserId(UUID userId) {
		return jobApplyRepository.findByUser_Id(userId);
	}

	// Get applications for a job
	public List<JobApply> getApplicationsByJobId(Long jobId) {
		return jobApplyRepository.findByJob_JobId(jobId);
	}
	
	public List<AppliedJobs> getApplicationsWithJobDetails(UUID userId) {
	    List<JobApply> jobApplications = jobApplyRepository.findApplicationsWithJobDetails(userId);

	    return jobApplications.stream()
	            .map(AppliedJobs::new) // ✅ Convert to DTO
	            .toList();
	}



	// Delete a job application
	public void deleteJobApplication(UUID jobApplicationId) {
	    if (!jobApplyRepository.existsById(jobApplicationId)) {
	        throw new IllegalArgumentException("Job application not found.");
	    }

	    jobApplyRepository.deleteById(jobApplicationId);

	    logger.info("Job application {} deleted successfully.", jobApplicationId);
	}

	// Check if a user has applied for a job
	public boolean hasUserApplied(Long jobId, UUID userId) {
		return jobApplyRepository.existsByJob_JobIdAndUser_Id(jobId, userId);
	}
	
	
	public boolean updateApplicationStatus(UUID jobApplicationId, ApplicationStatus newStatus) {
	    Optional<JobApply> optionalApplication = jobApplyRepository.findById(jobApplicationId);

	    if (optionalApplication.isPresent()) {
	        JobApply jobApplication = optionalApplication.get();
	        jobApplication.setApplicationStatus(newStatus);
	        jobApplyRepository.save(jobApplication);
	        logger.info("Updated application {} to status {}", jobApplicationId, newStatus);
	        return true;
	    }

	    return false;
	}

}
