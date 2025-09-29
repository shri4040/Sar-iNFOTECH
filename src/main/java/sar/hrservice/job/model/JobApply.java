package sar.hrservice.job.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_application")
public class JobApply {

	@Id
	@GeneratedValue(generator = "UUID")
	@Column(name = "jobapplication_id", updatable = false, nullable = false)
	private UUID jobApplicationId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "job_id", nullable = false) // Hibernate automatically maps to jobId in Job entity
	private Job job;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false) // Ensure the column name matches DB
	private User user;


	@Column(name = "resume_id", nullable = false)
	private UUID resumeId;

	@CreationTimestamp
	@Column(name = "applied_at", nullable = false, updatable = false)
	private LocalDateTime appliedAt;

	@Enumerated(EnumType.STRING) // ✅ Store as a string in DB
	@Column(name = "application_status", nullable = false)
	private ApplicationStatus applicationStatus = ApplicationStatus.UNDER_REVIEW; // Default value

	public ApplicationStatus getApplicationStatus() {
		return applicationStatus;
	}

	public void setApplicationStatus(ApplicationStatus applicationStatus) {
		this.applicationStatus = applicationStatus;
	}

	// Default constructor
	public JobApply() {
	}

	// Parameterized constructor
	public JobApply(UUID jobApplicationId, Job job, User user, UUID resumeId, LocalDateTime appliedAt) {
		this.jobApplicationId = jobApplicationId;
		this.job = job;
		this.user = user;
		this.resumeId = resumeId;
		this.appliedAt = appliedAt;
	}

	// Getters and Setters
	public UUID getJobApplicationId() {
		return jobApplicationId;
	}

	public void setJobApplicationId(UUID jobApplicationId) {
		this.jobApplicationId = jobApplicationId;
	}

	public Job getJob() {
		return job;
	}

	public void setJob(Job job) {
		this.job = job;
	}

	public User getUser() { // ✅ Getter for User
		return user;
	}

	public UUID getUserId() {
		return user != null ? user.getId() : null; // ✅ Fetch UUID safely
	}

	public String getUserFullName() { // ✅ Fetch Full Name
		return user != null ? user.getFullName() : "Unknown";
	}

	public Long getJobId() {
		return job != null ? job.getJobId() : null;
	}

	public void setUser(User user) {
		this.user = user;
	}
	
	

	public UUID getResumeId() {
		return resumeId;
	}

	public void setResumeId(UUID resumeId) {
		this.resumeId = resumeId;
	}

	public LocalDateTime getAppliedAt() {
		return appliedAt;
	}

	public void setAppliedAt(LocalDateTime appliedAt) {
		this.appliedAt = appliedAt;
	}

	@Override
	public String toString() {
		return "JobApply [jobApplicationId=" + jobApplicationId + ", job=" + job + ", user=" + user + ", resumeId="
				+ resumeId + ", appliedAt=" + appliedAt + ", applicationStatus=" + applicationStatus + "]";
	}

}