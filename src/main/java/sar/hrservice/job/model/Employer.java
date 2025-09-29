package sar.hrservice.job.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "employer", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email"),
    @UniqueConstraint(columnNames = "username")
})


public class Employer {
	public Employer() {
    }
    public Employer(UUID employerId, String name, String email, String username, String password, String contact,
			Company company, Role role) {
		super();
		this.employerId = employerId;
		this.name = name;
		this.email = email;
		this.username = username;
		this.password = password;
		this.contact = contact;
		this.company = company;
		this.role = role;
	}
    
	@Id
    @GeneratedValue
    @Column(name = "employer_id", columnDefinition = "UUID DEFAULT gen_random_uuid()")
    private UUID employerId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String contact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.EMPLOYER; // Default role

    // Getters and Setters

    public UUID getEmployerId() {
        return employerId;
    }

    public void setEmployerId(UUID employerId) {
        this.employerId = employerId;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "Employer [employerId=" + employerId + ", name=" + name + ", email=" + email + ", username=" + username
                + ", password=" + password + ", contact=" + contact + ", company=" + company + ", role=" + role + "]";
    }
}
