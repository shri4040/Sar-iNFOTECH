package sar.hrservice.job.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // UUID should use AUTO
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "full_name", nullable = false)  // 🔹 Map to "full_name"
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String contact;

    @Column(nullable = false)
    private String gender;

    @Column(name = "date_of_birth")  // Explicitly map to the correct column name
    private LocalDate dateOfBirth;


    @Column(nullable = false)
    private String password;  // Will be encrypted before saving
    
  
	@Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER; // Default role is USER

    // ✅ Constructor (required for authentication)
    public User(String username, String fullName, String email, String contact, String password, Role role) {
        this.id = UUID.randomUUID(); // Auto-generate UUID
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.contact = contact;
        this.password = password;
        this.role = (role != null) ? role : Role.USER; // Default to USER if null
    }

    

	// ✅ Default constructor (needed by JPA)
    public User() {
    }

    // ✅ Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User [id=" + id + ", username=" + username + ", fullName=" + fullName + ", email=" + email
                + ", contact=" + contact + ", gender=" + gender + ", dateOfBirth=" + dateOfBirth + ", password="
                + password + ", role=" + role + "]";
    }
}
