package sar.hrservice.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sar.hrservice.job.model.Job;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Find all jobs by their status
    List<Job> findByJobStatus(Job.JobStatus status);

    // Find a job by its title
    Optional<Job> findByJobTitle(String jobTitle);

    // Find jobs by job type (e.g., part-time, full-time, etc.)
    List<Job> findByJobType(Job.JobType jobType);

    // Find jobs by location
    List<Job> findByWorkLocation(String workLocation);

    // Find jobs by skills required (contains the keyword)
    List<Job> findBySkillsRequiredContaining(String keyword);

    // 🔹 Find jobs by company ID
    List<Job> findByCompany_CompanyId(UUID companyId);

    // 🔹 Find jobs by company name
    List<Job> findByCompany_CompanyName(String companyName);
    
    List<Job> findByIndustry(Job.Industry industry);

    
    
    
    @Query("SELECT j.jobTitle FROM Job j WHERE j.jobId = :jobId")
    String getJobTitleById(@Param("jobId") Long jobId);





}
