package sar.hrservice.job.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import sar.hrservice.job.model.Admin;
import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.User;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

public class CustomUserDetails implements UserDetails {
    private UUID userId;  
    private String username;
    private String password;
    private Employer employer;

    private Collection<? extends GrantedAuthority> authorities;

    // Constructor for User
    public CustomUserDetails(User user) {
        this.userId = user.getId(); // ✅ Assign userId
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.authorities = Collections.singleton(
            new SimpleGrantedAuthority("ROLE_" + user.getRole().name()) // Fix role
        );
    }

    // Constructor for Admin
    public CustomUserDetails(Admin admin) {
        this.userId = admin.getAdminId(); // ✅ Assign userId
        this.username = admin.getUsername();
        this.password = admin.getPassword();
        this.authorities = Collections.singleton(
            new SimpleGrantedAuthority("ROLE_" + admin.getRole().name()) // Fix role
        );
    }
    
    public CustomUserDetails(Employer employer) {
    	
        this.userId = employer.getEmployerId();
        this.username = employer.getUsername();
        this.password = employer.getPassword();
        this.authorities = Collections.singleton(
            new SimpleGrantedAuthority("ROLE_" + employer.getRole().name())
        );
        this.employer = employer; 
    }


    public UUID getId() {  // ✅ Add this method
        return userId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }
    
    public Employer getEmployer() {
        return this.employer;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
