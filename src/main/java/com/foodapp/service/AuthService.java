package com.foodapp.service;

import com.foodapp.dto.RegisterRequest;
import com.foodapp.exception.BadRequestException;
import com.foodapp.model.User;
import com.foodapp.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final UserRepository userRepository;

	public AuthService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public User register(RegisterRequest req) {
		User user = new User();
		user.setFullName(req.getFullName().trim());
		user.setEmail(req.getEmail().trim().toLowerCase());
		user.setPasswordHash(req.getPassword()); // raw here; hashed inside the repository, same as old code
		user.setPhone(req.getPhone());
		user.setAddress(req.getAddress());

		int id = userRepository.registerUser(user);
		if (id <= 0) {
			throw new BadRequestException("Email already registered.");
		}
		user.setUserId(id);
		return user;
	}

	public User login(String email, String password) {
		String normalizedEmail = email != null ? email.trim().toLowerCase() : "";
		return userRepository.loginUser(normalizedEmail, password);
	}
}
