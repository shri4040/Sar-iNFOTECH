package sar.hrservice.job.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import sar.hrservice.job.model.Company;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

	    // 🔹 Find a company by its name
	    Optional<Company> findByCompanyName(String companyName);

	    // 🔹 Check if a company exists by name
	    boolean existsByCompanyName(String companyName);

	    // 🔹 Find a company by its ID
	    Optional<Company> findByCompanyId(UUID companyId);
	}


