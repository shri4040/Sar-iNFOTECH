package sar.hrservice.job.model;

import java.util.UUID;

public class UserProfile {
    private String username;
    private String fullName;
    private String email;
    private String contact;

    // ✅ Constructor to map User entity to DTO
    public UserProfile( String username, String fullName, String email, String contact) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.contact = contact;
    }

    // ✅ Constructor to convert User entity to DTO
    public UserProfile(sar.hrservice.job.model.User user) {
        this.username = user.getUsername();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.contact = user.getContact();
    }

    // ✅ Getters and Setters
    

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
    }

   
