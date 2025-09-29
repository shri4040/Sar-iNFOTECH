package sar.hrservice.job.model;

public class EmployerProfile {
	private String username;
    private String name;
    private String email;
    private String contactNumber;
    private Company company;

    public EmployerProfile(Employer employer) {
        this.username = employer.getUsername();
        this.name = employer.getName(); // assuming your User entity has a 'name' field
        this.email = employer.getEmail();
        this.contactNumber = employer.getContact();
        this.company = employer.getCompany();
    }

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getContactNumber() {
		return contactNumber;
	}

	public void setContactNumber(String contactNumber) {
		this.contactNumber = contactNumber;
	}

	public Company getCompany() {
        return company;
    }

}
