package sar.hrservice.job.model;

import java.util.UUID;

public class JobApplicationDTO {

	private UUID jobApplicationId;
	private Long jobId; // ✅ Added jobId
	private UUID userId;
	private UUID resumeId;
	private ApplicationStatus applicationStatus;
	private String fullName; // ✅ Changed to fullName

	public JobApplicationDTO(UUID jobApplicationId, Long jobId, UUID userId, UUID resumeId,
			ApplicationStatus applicationStatus, String fullName) {
		this.jobApplicationId = jobApplicationId;
		this.jobId = jobId;
		this.userId = userId;
		this.resumeId = resumeId;
		this.applicationStatus = applicationStatus;
		this.fullName = fullName; // ✅ Initialize fullName
	}

	public UUID getJobApplicationId() {
		return jobApplicationId;
	}

	public Long getJobId() {
		return jobId;
	}

	public UUID getUserId() {
		return userId;
	}

	public UUID getResumeId() {
		return resumeId;
	}

	public void setApplicationStatus(ApplicationStatus applicationStatus) {
		this.applicationStatus = applicationStatus;
	}

	public ApplicationStatus getApplicationStatus() {
		return applicationStatus;
	}

	public String getFullName() { // ✅ Getter for fullName
		return fullName;
	}

}
