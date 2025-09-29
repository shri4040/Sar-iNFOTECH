package sar.hrservice.job.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job")
public class Job {

	public Job() {
	}

	public Job( String jobTitle, String jobResponsibility, String salaryPackage, String jobDescription,
			String workLocation, String skillsRequired, String experienceRequired, JobType jobType, JobStatus jobStatus,
			String specialInstructions,Industry industry, Company company) {
		this.jobTitle = jobTitle;
		this.jobResponsibility = jobResponsibility;
		this.salaryPackage = salaryPackage;
		this.jobDescription = jobDescription;
		this.workLocation = workLocation;
		this.skillsRequired = skillsRequired;
		this.experienceRequired = experienceRequired;
		this.jobType = jobType;
		this.jobStatus = jobStatus;
		this.specialInstructions = specialInstructions;
		this.company = company;
		this.industry=industry;

	}

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "job_seq")
	@SequenceGenerator(name = "job_seq", sequenceName = "job_sequence", allocationSize = 1)
	@Column(name = "job_id") // Explicitly set column name
	private Long jobId;

	@Column(nullable = false, length = 255)
	private String jobTitle;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String jobResponsibility;

	@Column(nullable = false, length = 50)
	private String salaryPackage;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String jobDescription;

	@Column(nullable = false, length = 255)
	private String workLocation;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String skillsRequired;

	@Column(nullable = false, length = 50)
	private String experienceRequired;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobType jobType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobStatus jobStatus;

	@Column(columnDefinition = "TEXT")
	private String specialInstructions;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Industry industry;


	// ✅ Correct Many-to-One mapping with Company
	@ManyToOne
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;

	@Column(nullable = false, updatable = false)
	private LocalDateTime postedAt = LocalDateTime.now(); // Automatically set when created

	// Getters and Setters
	public LocalDateTime getPostedAt() {
		return postedAt;
	}

	public void setPostedAt(LocalDateTime postedAt) {
		this.postedAt = postedAt;
	}

	public Long getJobId() {
		return jobId;
	}

	public void setJobId(Long jobId) {
		this.jobId = jobId;
	}

	public String getJobTitle() {
		return jobTitle;
	}
	public Industry getIndustry() {
	    return industry;
	}

	public void setIndustry(Industry industry) {
	    this.industry = industry;
	}


	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public String getJobResponsibility() {
		return jobResponsibility;
	}

	public void setJobResponsibility(String jobResponsibility) {
		this.jobResponsibility = jobResponsibility;
	}

	public String getSalaryPackage() {
		return salaryPackage;
	}

	public void setSalaryPackage(String salaryPackage) {
		this.salaryPackage = salaryPackage;
	}

	public String getJobDescription() {
		return jobDescription;
	}

	public void setJobDescription(String jobDescription) {
		this.jobDescription = jobDescription;
	}

	public String getWorkLocation() {
		return workLocation;
	}

	public void setWorkLocation(String workLocation) {
		this.workLocation = workLocation;
	}

	public String getSkillsRequired() {
		return skillsRequired;
	}

	public void setSkillsRequired(String skillsRequired) {
		this.skillsRequired = skillsRequired;
	}

	public String getExperienceRequired() {
		return experienceRequired;
	}

	public void setExperienceRequired(String experienceRequired) {
		this.experienceRequired = experienceRequired;
	}

	public JobType getJobType() {
		return jobType;
	}

	public void setJobType(JobType jobType) {
		this.jobType = jobType;
	}

	public JobStatus getJobStatus() {
		return jobStatus;
	}

	public void setJobStatus(JobStatus jobStatus) {
		this.jobStatus = jobStatus;
	}

	public String getSpecialInstructions() {
		return specialInstructions;
	}

	public void setSpecialInstructions(String specialInstructions) {
		this.specialInstructions = specialInstructions;
	}

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	// JobType enum
	public enum JobType {
		PART_TIME, FULL_TIME, CONTRACT_HIRING
	}

	// JobStatus enum
	public enum JobStatus {
		ACTIVE, DISABLED, PENDING
	}
	
	public enum Industry {
	    // Technology & IT
	    INFORMATION_TECHNOLOGY,
	    SOFTWARE_DEVELOPMENT,
	    CYBER_SECURITY,
	    ARTIFICIAL_INTELLIGENCE,
	    DATA_SCIENCE,
	    CLOUD_COMPUTING,
	    INTERNET_OF_THINGS,

	    // Healthcare & Life Sciences
	    HEALTHCARE,
	    HOSPITAL_ADMINISTRATION,
	    PHARMACEUTICAL,
	    BIOTECHNOLOGY,
	    MEDICAL_DEVICES,

	    // Finance & Business
	    FINANCE,
	    BANKING,
	    ACCOUNTING,
	    INVESTMENT_BANKING,
	    INSURANCE,
	    FINTECH,

	    // Education & Research
	    EDUCATION,
	    HIGHER_EDUCATION,
	    E_LEARNING,
	    SCIENTIFIC_RESEARCH,

	    // Manufacturing & Engineering
	    MANUFACTURING,
	    MECHANICAL_ENGINEERING,
	    ELECTRICAL_ENGINEERING,
	    CIVIL_ENGINEERING,
	    INDUSTRIAL_AUTOMATION,

	    // Retail & Consumer
	    RETAIL,
	    ECOMMERCE,
	    WHOLESALE,
	    FASHION_AND_APPAREL,

	    // Media & Communication
	    MEDIA,
	    JOURNALISM,
	    ADVERTISING,
	    PUBLIC_RELATIONS,
	    ENTERTAINMENT,

	    // Travel & Hospitality
	    HOSPITALITY,
	    TRAVEL_AND_TOURISM,
	    FOOD_AND_BEVERAGE,
	    AIRLINES_AND_AVIATION,

	    // Logistics & Transportation
	    LOGISTICS,
	    SUPPLY_CHAIN,
	    TRANSPORTATION,
	    SHIPPING_AND_MARITIME,

	    // Energy & Environment
	    ENERGY,
	    RENEWABLE_ENERGY,
	    OIL_AND_GAS,
	    ENVIRONMENTAL_SERVICES,

	    // Government & Public Sector
	    GOVERNMENT,
	    MILITARY_AND_DEFENSE,
	    PUBLIC_ADMINISTRATION,
	    LAW_ENFORCEMENT,

	    // Construction & Real Estate
	    CONSTRUCTION,
	    REAL_ESTATE,
	    ARCHITECTURE,

	    // Legal & Consulting
	    LEGAL_SERVICES,
	    CONSULTING,
	    HUMAN_RESOURCES,

	    // Agriculture & Natural Resources
	    AGRICULTURE,
	    FORESTRY,
	    FISHERIES,
	    MINING,

	    // Miscellaneous
	    NON_PROFIT,
	    SPORTS_AND_RECREATION,
	    CUSTOMER_SERVICE,
	    TELECOMMUNICATIONS,
	    AEROSPACE,
	    AUTOMOTIVE,
	    OTHER
	}

	@Override
	public String toString() {
		return "Job [jobId=" + jobId + ", jobTitle=" + jobTitle + ", jobResponsibility=" + jobResponsibility
				+ ", salaryPackage=" + salaryPackage + ", jobDescription=" + jobDescription + ", workLocation="
				+ workLocation + ", skillsRequired=" + skillsRequired + ", experienceRequired=" + experienceRequired
				+ ", jobType=" + jobType + ", jobStatus=" + jobStatus + ", specialInstructions=" + specialInstructions
				+ ", industry=" + industry + ", company=" + company + ", postedAt=" + postedAt + "]";
	}



}
