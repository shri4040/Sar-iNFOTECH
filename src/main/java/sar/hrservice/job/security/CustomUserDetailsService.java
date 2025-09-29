package sar.hrservice.job.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.Admin;
import sar.hrservice.job.model.Employer;
import sar.hrservice.job.repository.UserRepository;
import sar.hrservice.job.repository.AdminRepository;
import sar.hrservice.job.repository.EmployerRepository;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final EmployerRepository employerRepository;


    public CustomUserDetailsService(UserRepository userRepository, AdminRepository adminRepository, EmployerRepository employerRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.employerRepository = employerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // First, try finding a user
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);
        if (userOptional.isPresent()) {
            User user = userOptional.get();

            return new CustomUserDetails(user);  // Return User details
        }

        // If no user found, try finding an admin
        Optional<Admin> adminOptional = adminRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);
        if (adminOptional.isPresent()) {
            return new CustomUserDetails(adminOptional.get()); // Return Admin details
        }
        
        Optional<Employer> employerOptional = employerRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);
        if (employerOptional.isPresent()) {
            return new CustomUserDetails(employerOptional.get());
        }

        // If neither user nor admin found, throw an error
        throw new UsernameNotFoundException("User/Admin not found with username or email: " + usernameOrEmail);
    }
}
