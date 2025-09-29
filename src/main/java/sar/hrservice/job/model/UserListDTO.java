package sar.hrservice.job.model;

import java.time.LocalDate;
import java.util.UUID;
import sar.hrservice.job.model.Role;

public class UserListDTO {
	private final UUID id;
	private final String username;
	private final String fullName;
	private final String email;
	private final String contact;
	private final String gender;
	private final LocalDate dateOfBirth;
	private final Role role;

	public UserListDTO(UUID id, String username, String fullName, String email, String contact, String gender,
			LocalDate dateOfBirth, Role role) {
		this.id = id;
		this.username = username;
		this.fullName = fullName;
		this.email = email;
		this.contact = contact;
		this.gender = gender;
		this.dateOfBirth = dateOfBirth;
		this.role = role;
	}

	public UUID getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getContact() {
		return contact;
	}

	public String getGender() {
		return gender;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public Role getRole() {
		return role;
	}
}
