package sar.hrservice.job.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.security.PermitAll;
import sar.hrservice.job.model.Job;
import sar.hrservice.job.model.Job.Industry;
import sar.hrservice.job.service.JobService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    @Autowired
    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    
    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job, @RequestParam String companyName) {
        Job createdJob = jobService.createJob(job, companyName);
        return ResponseEntity.ok(createdJob);
    }




    // ✅ Fetch all jobs
    @GetMapping
    @PermitAll
    public ResponseEntity<List<Job>> getAllJobs() {
        List<Job> jobs = jobService.getAllJobs();
        return jobs.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(jobs);
    }
    
    // ✅ Fetch all jobs by Status
    @GetMapping("/active")
    public ResponseEntity<List<Job>> getActiveJobs() {
        return ResponseEntity.ok(jobService.findByJobStatus(Job.JobStatus.ACTIVE));
    }
    
    // ✅ Fetch all jobs by Industry
    @GetMapping("/industry")
    @PermitAll
    public ResponseEntity<List<Job>> getJobsByIndustry(@RequestParam("industry") Job.Industry industry) {
        List<Job> jobs = jobService.findByIndustry(industry);
        return jobs.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(jobs);
    }
    
    @GetMapping("/industries")
    public ResponseEntity<List<String>> getAllIndustries() {
        List<String> industries = Arrays.stream(Industry.values())
                                        .map(Enum::name)
                                        .collect(Collectors.toList());
        return ResponseEntity.ok(industries);
    }




    // ✅ Get a job by ID
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Get jobs by company ID
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Job>> getJobsByCompanyId(@PathVariable UUID companyId) {
        List<Job> jobs = jobService.getJobsByCompanyId(companyId);
        return jobs.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(jobs);
    }

    // ✅ Update a job (Restricted to Employers & Admins)
    @PreAuthorize("hasRole('EMPLOYER') or hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(@PathVariable Long id, @RequestBody Job job) {
        return ResponseEntity.ok(jobService.updateJob(id, job));
    }

    // ✅ Delete a job (Restricted to Admins)
    @PreAuthorize("hasRole('EMPLOYER') or hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok("Job deleted successfully!");
    }
}
