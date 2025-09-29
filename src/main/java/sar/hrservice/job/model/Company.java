package sar.hrservice.job.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "companies")
public class Company {

    
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID companyId; // 🔹 UUID as Primary Key

    @Column(nullable = false, unique = true, length = 255)
	    private String companyName;
	  
    // Default constructor
    public Company() {}

    public Company(UUID companyId, String companyName) {
        this.companyId = companyId;
        this.companyName = companyName;
    }

    // Getters & Setters
    public UUID getCompanyId() {
        return companyId;
    }

    public void setCompanyId(UUID companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    @Override
	public String toString() {
		return "Company [companyId=" + companyId + ", companyName=" + companyName + "]";
	}

}
