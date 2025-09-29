package sar.hrservice.job.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sar.hrservice.job.model.Company;
import sar.hrservice.job.repository.CompanyRepository;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin("*") // Allow frontend to access API
public class CompanyController {
	 private final CompanyRepository companyRepository;

	    public CompanyController(CompanyRepository companyRepository) {
	        this.companyRepository = companyRepository;
	    }

	    // 1️⃣ Fetch all companies
	    @GetMapping
	    public List<Company> getAllCompanies() {
	        return companyRepository.findAll();
	    }

	    // 2️⃣ Fetch company by ID
	    @GetMapping("/{companyId}")
	    public ResponseEntity<Company> getCompanyById(@PathVariable UUID companyId) {
	        return companyRepository.findById(companyId)
	                .map(ResponseEntity::ok)
	                .orElse(ResponseEntity.notFound().build());
	    }

	    // 3️⃣ Update company details
	    @PutMapping("/{companyId}")
	    public ResponseEntity<?> updateCompany(@PathVariable UUID companyId, @RequestBody Company company) {
	        return companyRepository.findById(companyId)
	                .map(existingCompany -> {
	                    existingCompany.setCompanyName(company.getCompanyName());
	                    companyRepository.save(existingCompany);
	                    return ResponseEntity.ok(existingCompany);
	                }).orElse(ResponseEntity.notFound().build());
	    }

	    // 4️⃣ Delete a company
	    @DeleteMapping("/{companyId}")
	    public ResponseEntity<?> deleteCompany(@PathVariable UUID companyId) {
	        if (!companyRepository.existsById(companyId)) {
	            return ResponseEntity.notFound().build();
	        }
	        companyRepository.deleteById(companyId);
	        return ResponseEntity.ok("Company deleted successfully!");
	    }
}
