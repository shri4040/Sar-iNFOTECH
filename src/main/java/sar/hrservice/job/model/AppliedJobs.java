package sar.hrservice.job.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class AppliedJobs {
	private UUID jobApplicationId;
	private Long jobId;
	private String jobTitle;
	private String jobType;
	private String experienceRequired;
	private String workLocation;
	private String salaryPackage;
	private LocalDateTime appliedAt;
	private String applicationStatus;

	public AppliedJobs(JobApply jobApply) {
		this.jobApplicationId = jobApply.getJobApplicationId();
		this.jobId = jobApply.getJob().getJobId();
		this.jobTitle = jobApply.getJob().getJobTitle();
		this.jobType = jobApply.getJob().getJobType().name(); // ✅ Convert Enum to String
		this.experienceRequired = jobApply.getJob().getExperienceRequired();
		this.workLocation = jobApply.getJob().getWorkLocation();
		this.salaryPackage = jobApply.getJob().getSalaryPackage();
		this.appliedAt = jobApply.getAppliedAt();
		this.applicationStatus = jobApply.getApplicationStatus().toString();
	}

	public UUID getJobApplicationId() {
		return jobApplicationId;
	}

	public Long getJobId() {
		return jobId;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public String getJobType() {
		return jobType;
	} 

	

	public String getExperienceRequired() {
		return experienceRequired;
	}

	public String getWorkLocation() {
		return workLocation;
	}

	public String getSalaryPackage() {
		return salaryPackage;
	}

	public LocalDateTime getAppliedAt() {
		return appliedAt;
	}

	public String getApplicationStatus() {
		return applicationStatus;
	}
	
	@Override
	public String toString() {
		return "AppliedJobs [jobApplicationId=" + jobApplicationId + ", jobId=" + jobId + ", jobTitle=" + jobTitle
				+ ", jobType=" + jobType + ", experienceRequired=" + experienceRequired + ", workLocation="
				+ workLocation + ", salaryPackage=" + salaryPackage + ", appliedAt=" + appliedAt
				+ ", applicationStatus=" + applicationStatus + "]";
	}

}
