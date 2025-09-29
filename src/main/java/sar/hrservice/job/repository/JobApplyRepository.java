package sar.hrservice.job.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sar.hrservice.job.model.ApplicationStatus;
import sar.hrservice.job.model.JobApply;
import sar.hrservice.job.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobApplyRepository extends JpaRepository<JobApply, UUID> {

	boolean existsByJob_JobIdAndUser_Id(Long jobId, UUID userId);

	List<JobApply> findByUser_Id(UUID userId);


	// Find job applications by job ID
	List<JobApply> findByJob_JobId(Long jobId);

	@Query("SELECT ja FROM JobApply ja JOIN FETCH ja.job j JOIN FETCH ja.user u WHERE ja.job.jobId = :jobId")
	Page<JobApply> findApplicationsByJobId(@Param("jobId") Long jobId, Pageable pageable);

	List<JobApply> findByApplicationStatus(ApplicationStatus status);

	@Query("SELECT ja FROM JobApply ja JOIN FETCH ja.job j JOIN FETCH ja.user u WHERE ja.user.id = :userId")
	List<JobApply> findApplicationsWithJobDetails(@Param("userId") UUID userId);

}
