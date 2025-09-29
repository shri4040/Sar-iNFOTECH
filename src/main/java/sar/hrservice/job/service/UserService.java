package sar.hrservice.job.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Role;
import sar.hrservice.job.model.User;
import sar.hrservice.job.model.UserListDTO;
import sar.hrservice.job.repository.UserRepository;
import sar.hrservice.job.security.CustomUserDetails;
import sar.hrservice.job.security.JwtService;

@Service
public class UserService {

	@Autowired
	private final UserRepository userRepository;

	@Autowired
	private final PasswordEncoder passwordEncoder;

	@Autowired
	private final JwtService jwtService;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	// ✅ Find user by username
	@Transactional(readOnly = true)
	public User findByUsername(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
	}

	// ✅ Update contact number
	@Transactional
	public boolean updateContact(String username, String newContact) {
		User user = findByUsername(username);
		user.setContact(newContact);
		userRepository.save(user);
		return true;
	}

	public User findById(UUID userId) {
		return userRepository.findById(userId).orElse(null);
	}

	// ✅ Register a new user
	public User registerUser(User user) {
		if (userRepository.findByEmail(user.getEmail()).isPresent()) {
			throw new IllegalArgumentException("Email already registered!");
		}

		if (userRepository.findByUsername(user.getUsername()).isPresent()) {
			throw new IllegalArgumentException("Username already taken!");
		}

		// Encrypt the password before saving
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		user.setRole(Role.USER); // Default role

		return userRepository.save(user);
	}

	// ✅ Authenticate user and generate JWT token
	public String authenticateUser(String usernameOrEmail, String password) {
		User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
				.orElseThrow(() -> new IllegalArgumentException("User not found."));

		if (!passwordEncoder.matches(password, user.getPassword())) {
			throw new IllegalArgumentException("Invalid credentials.");
		}

		return jwtService.generateToken(new CustomUserDetails(user), user.getId(), user.getRole());
	}

	@Transactional(readOnly = true)
	public boolean existsByUsernameOrEmail(String usernameOrEmail) {
		return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail).isPresent();
	}
	
	 @Transactional(readOnly = true)
	    public List<UserListDTO> getAllUsers() {
	        List<User> users = userRepository.findAll();  // Fetch all users from the database
	        return users.stream()
	                    .map(user -> new UserListDTO(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(),
	                                            user.getContact(), user.getGender(), user.getDateOfBirth(), user.getRole()))
	                    .collect(Collectors.toList());  // Map users to UserDTO and collect in a list
	    }
	 
	 public boolean deleteUser(UUID userId) {
	        if (!userRepository.existsById(userId)) {
	            return false;
	        }
	        userRepository.deleteById(userId);
	        return true;
	    }


}
