package sar.hrservice.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import sar.hrservice.job.model.Resume;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, UUID> {

	Optional<Resume> findByUserId(UUID userId);

	boolean existsByUserId(UUID userId);

	@Modifying
	@Transactional
	@Query("DELETE FROM Resume r WHERE r.userId = :userId")
	void deleteByUserId(UUID userId);

}
