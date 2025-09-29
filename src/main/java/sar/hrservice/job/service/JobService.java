package sar.hrservice.job.service;

import sar.hrservice.job.model.Job;
import sar.hrservice.job.model.Job.JobStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobService {

	Job createJob(Job job, String companyName); // Create a job linked to a company

	List<Job> getAllJobs(); // Fetch all jobs

	Optional<Job> getJobById(Long id); // Fetch job by its ID

	List<Job> getJobsByCompanyId(UUID companyId); // Fetch jobs by company ID

	Job updateJob(Long id, Job job); // Update job details

	void deleteJob(Long id); // Delete job
	
	List<Job> findByJobStatus(JobStatus status);
	
    List<Job> findByIndustry(Job.Industry industry);


	
	
}
