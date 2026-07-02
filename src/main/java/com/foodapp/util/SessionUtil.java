package com.foodapp.util;

import com.foodapp.exception.UnauthorizedException;
import com.foodapp.model.User;
import jakarta.servlet.http.HttpSession;

// Centralizes the "is someone logged in / are they admin" checks that used
// to be repeated at the top of every servlet's doGet/doPost.
public class SessionUtil {

	private SessionUtil() {
	}

	public static User requireLogin(HttpSession session) {
		if (session == null) {
			throw new UnauthorizedException("Please log in first.");
		}
		User user = (User) session.getAttribute("user");
		if (user == null) {
			throw new UnauthorizedException("Please log in first.");
		}
		return user;
	}

	public static User requireAdmin(HttpSession session) {
		User user = requireLogin(session);
		if (!"admin".equals(user.getRole())) {
			throw new UnauthorizedException("Admin access required.");
		}
		return user;
	}
}
