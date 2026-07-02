package com.foodapp.exception;

// Thrown when there is no logged-in user in session, or the logged-in
// user does not have the right role (e.g. non-admin hitting /api/admin/**).
public class UnauthorizedException extends RuntimeException {
	public UnauthorizedException(String message) {
		super(message);
	}
}
