package com.foodapp.model;

import java.sql.Timestamp;

public class User {
	private int userId;
	private String fullName;
	private String email;
	private String passwordHash;
	private String phone;
	private String address;
	private String role;
	private Timestamp createdAt;

	public int getUserId() {
		return userId;
	}

	public void setUserId(int v) {
		userId = v;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String v) {
		fullName = v;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String v) {
		email = v;
	}

	// Never serialized back to clients - see UserRepository / DTOs
	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String v) {
		passwordHash = v;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String v) {
		phone = v;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String v) {
		address = v;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String v) {
		role = v;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp v) {
		createdAt = v;
	}
}
