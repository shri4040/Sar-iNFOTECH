package sar.hrservice.job.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sar.hrservice.job.model.Company;
import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.Role;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.UserListDTO;
import sar.hrservice.job.repository.CompanyRepository;
import sar.hrservice.job.repository.EmployerRepository;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.security.JwtService;


@Service
public class EmployerService {
	

    @Autowired
    private EmployerRepository employerRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;
    
	@Transactional
	public Employer registerEmployer(Employer employer, String companyName) {
	    // Check if username or email already exists
	    if (employerRepository.findByEmail(employer.getEmail()).isPresent()) {
	        throw new IllegalArgumentException("Email already registered!");
	    }

	    if (employerRepository.findByUsername(employer.getUsername()).isPresent()) {
	        throw new IllegalArgumentException("Username already taken!");
	    }

	    // ✅ Check if company exists or create a new one
	    Optional<Company> existingCompany = companyRepository.findByCompanyName(companyName);
	    Company company;

	    if (existingCompany.isPresent()) {
	        company = existingCompany.get(); // ✅ Use existing company
	    } else {
	        company = new Company();
	        company.setCompanyName(companyName);
	        company = companyRepository.save(company); // ✅ Save new company
	    }

	    // Set the company and other employer details
	    employer.setCompany(company);
	    employer.setPassword(passwordEncoder.encode(employer.getPassword()));
	    employer.setRole(Role.EMPLOYER); // Default role

	    return employerRepository.save(employer); // ✅ Save employer
	}
	
	public String authenticateEmployer(String usernameOrEmail, String password) {
	    Employer employer = employerRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
	            .orElseThrow(() -> new IllegalArgumentException("Employer not found."));

	    if (!passwordEncoder.matches(password, employer.getPassword())) {
	        throw new IllegalArgumentException("Invalid credentials.");
	    }

	    return jwtService.generateToken(new CustomUserDetails(employer), employer.getEmployerId(), employer.getRole());
	}

	@Transactional(readOnly = true)
	public Employer findByUsername(String username) {
        return employerRepository.findByUsername(username)
                .orElseThrow(() -> new EmployerNotFoundException("Employer not found with username: " + username));
    }
	
	
	
	@Transactional(readOnly = true)
	public List<Employer> getAllUsers() {
	    return employerRepository.findAll(); // Fetch and return the list of Employer entities directly
	}





}
