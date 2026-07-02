package com.foodapp.controller;

import com.foodapp.dto.ApiResponse;
import com.foodapp.dto.LoginRequest;
import com.foodapp.dto.RegisterRequest;
import com.foodapp.dto.UserResponse;
import com.foodapp.exception.UnauthorizedException;
import com.foodapp.model.User;
import com.foodapp.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest req) {
		User user = authService.register(req);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Registered successfully. You can now log in.", UserResponse.from(user)));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
		User user = authService.login(req.getEmail(), req.getPassword());
		if (user == null) {
			throw new UnauthorizedException("Invalid email or password.");
		}

		session.setAttribute("user", user);
		session.setAttribute("userId", user.getUserId());
		session.setAttribute("role", user.getRole());
		session.setMaxInactiveInterval(30 * 60);

		return ResponseEntity.ok(ApiResponse.ok("Login successful.", UserResponse.from(user)));
	}

	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<Void>> logout(HttpSession session) {
		session.invalidate();
		return ResponseEntity.ok(ApiResponse.ok("Logged out."));
	}

	// Lets the frontend check "am I logged in" without guessing from cookies
	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(HttpSession session) {
		User user = (User) session.getAttribute("user");
		if (user == null) {
			throw new UnauthorizedException("Not logged in.");
		}
		return ResponseEntity.ok(UserResponse.from(user));
	}
}
