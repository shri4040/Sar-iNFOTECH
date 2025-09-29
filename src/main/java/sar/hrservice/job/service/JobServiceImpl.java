package sar.hrservice.job.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import sar.hrservice.job.model.Company;
import sar.hrservice.job.model.Job;
import sar.hrservice.job.model.Job.JobStatus;
import sar.hrservice.job.repository.CompanyRepository;
import sar.hrservice.job.repository.JobRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public JobServiceImpl(JobRepository jobRepository, CompanyRepository companyRepository) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional
    public Job createJob(Job job, String companyName) {
        // Check if the company already exists
        Optional<Company> existingCompany = companyRepository.findByCompanyName(companyName);
        Company company;

        if (existingCompany.isPresent()) {
            company = existingCompany.get(); // Use existing company
        } else {
            company = new Company();
            company.setCompanyName(companyName);
            company = companyRepository.save(company); // Save new company
        }

        job.setCompany(company); // Set the company for the job
        return jobRepository.save(job); // Save the job
    }
   
    @Override
    public List<Job> findByJobStatus(JobStatus status) {
        return jobRepository.findByJobStatus(status);
    }




    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public Optional<Job> getJobById(Long id) {
        return jobRepository.findById(id);
    }

    @Override
    public List<Job> getJobsByCompanyId(UUID companyId) {
        return jobRepository.findByCompany_CompanyId(companyId);
    }

    @Override
    public Job updateJob(Long id, Job job) {
        Optional<Job> optionalJob = getJobById(id);
        if (optionalJob.isEmpty()) {
            throw new JobNotFoundException("Job with ID " + id + " not found!");
        }

        Job existingJob = optionalJob.get();
        existingJob.setJobTitle(job.getJobTitle());
        existingJob.setJobDescription(job.getJobDescription());
        existingJob.setJobResponsibility(job.getJobResponsibility());
        existingJob.setSalaryPackage(job.getSalaryPackage());
        existingJob.setWorkLocation(job.getWorkLocation());
        existingJob.setSkillsRequired(job.getSkillsRequired());
        existingJob.setExperienceRequired(job.getExperienceRequired());
        existingJob.setJobType(job.getJobType());
        existingJob.setIndustry(job.getIndustry());
        existingJob.setJobStatus(job.getJobStatus());
        existingJob.setSpecialInstructions(job.getSpecialInstructions());

        return jobRepository.save(existingJob);
    }

    @Override
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new JobNotFoundException("Job with ID " + id + " not found!");
        }
        jobRepository.deleteById(id);
    }
    
    @Override
    public List<Job> findByIndustry(Job.Industry industry) {
        return jobRepository.findByIndustry(industry);
    }

    
    private String formatPostedAt(LocalDateTime postedAt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM, yyyy");
        return postedAt.format(formatter);
    }

}
